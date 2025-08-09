package org.traccar.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.traccar.config.Config;
import org.traccar.model.Device;
import org.traccar.model.Event;
import org.traccar.model.Position;
import org.traccar.model.RobocallLog;
import org.traccar.model.User;
import org.traccar.notificators.NotificatorRobocall;
import org.traccar.storage.Storage;
import org.traccar.storage.StorageException;
import org.traccar.storage.query.Columns;
import org.traccar.storage.query.Condition;
import org.traccar.storage.query.Request;

import jakarta.inject.Inject;
import jakarta.inject.Provider;
import jakarta.inject.Singleton;

import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Singleton
public class RobocallRetryManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(RobocallRetryManager.class);

    private static final int RETRY_INTERVAL_MINUTES = 2;
    // private static final int MAX_RETRY_ATTEMPTS = 3; // Optional limit, currently disabled

    private final Storage storage;
    private final Provider<NotificatorRobocall> notificatorRobocallProvider;
    private final ScheduledExecutorService scheduler;

    @Inject
    public RobocallRetryManager(
            Config config,
            Storage storage,
            Provider<NotificatorRobocall> notificatorRobocallProvider) {

        this.storage = storage;
        this.notificatorRobocallProvider = notificatorRobocallProvider;
        this.scheduler = Executors.newScheduledThreadPool(2);
        startRetryProcessor();
    }

    private void startRetryProcessor() {
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                processRetries();
            } catch (Exception e) {
                LOGGER.error("Error processing robocall retries", e);
            }
        }, 1, 1, TimeUnit.MINUTES);
    }

    public void scheduleRetry(String rcId) {
        try {
            RobocallLog robocallLog = storage.getObject(RobocallLog.class, new Request(
                    new Columns.All(), new Condition.Equals("rcId", rcId)));

            if (robocallLog == null) {
                LOGGER.warn("Cannot schedule retry - robocall log not found for rc_id: {}", rcId);
                return;
            }

            // Remove max retry check for infinite retry until success
            /*
            if (robocallLog.getRetryCount() >= MAX_RETRY_ATTEMPTS) {
                LOGGER.info("Max retry attempts reached for rc_id: {}", rcId);
                return;
            }
            */

            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.MINUTE, RETRY_INTERVAL_MINUTES);
            robocallLog.setNextRetryAt(calendar.getTime());
            robocallLog.setRetryCount(robocallLog.getRetryCount() + 1);
            robocallLog.setUpdatedAt(new Date());

            storage.updateObject(robocallLog, new Request(
                    new Columns.Include("nextRetryAt", "retryCount", "updatedAt"),
                    new Condition.Equals("id", robocallLog.getId())));

            LOGGER.info("Scheduled retry {} for rc_id: {} at {}",
                    robocallLog.getRetryCount(), rcId, calendar.getTime());

        } catch (StorageException e) {
            LOGGER.error("Error scheduling robocall retry for rc_id: {}", rcId, e);
        }
    }

    private void processRetries() {
        try {
            Date now = new Date();
            Collection<RobocallLog> retryLogs = storage.getObjects(RobocallLog.class, new Request(
                new Columns.All(),
                new Condition.And(
                new Condition.Compare("nextRetryAt", "<=", "nextRetryAt", now),
                new Condition.Or(
                new Condition.Or(
                new Condition.Or(
                new Condition.Equals("callStatus", null),
                new Condition.Equals("callStatus", "")
            ),
            new Condition.Equals("callStatus", "failed")
        ),
        new Condition.Or(
            new Condition.Equals("callStatus", "no-answer"),
            new Condition.Equals("callStatus", "busy")
        )
    )
)
            ));

            for (RobocallLog robocallLog : retryLogs) {
                try {
                    LOGGER.info("Processing retry for rc_id: {}, attempt: {}",
                            robocallLog.getRcId(), robocallLog.getRetryCount());

                    robocallLog.setNextRetryAt(null);
                    storage.updateObject(robocallLog, new Request(
                            new Columns.Include("nextRetryAt"),
                            new Condition.Equals("id", robocallLog.getId())));

                    retryRobocall(robocallLog);

                } catch (Exception e) {
                    LOGGER.error("Error retrying robocall for rc_id: {}", robocallLog.getRcId(), e);
                }
            }

        } catch (StorageException e) {
            LOGGER.error("Error fetching robocall logs for retry", e);
        }
    }

    private void retryRobocall(RobocallLog robocallLog) throws StorageException {

        Device device = storage.getObject(Device.class, new Request(
                new Columns.All(), new Condition.Equals("id", robocallLog.getDeviceId())));

        Event event = storage.getObject(Event.class, new Request(
                new Columns.All(), new Condition.Equals("id", robocallLog.getEventId())));

        User user = storage.getObject(User.class, new Request(
                new Columns.All(), new Condition.Equals("id", robocallLog.getUserId())));

        Position position = null;
        if (event != null && event.getPositionId() > 0) {
            position = storage.getObject(Position.class, new Request(
                    new Columns.All(), new Condition.Equals("id", event.getPositionId())));
        }

        if (device == null || event == null || user == null) {
            LOGGER.warn("Cannot retry robocall - missing required objects for rc_id: {}", robocallLog.getRcId());
            return;
        }

        try {
            notificatorRobocallProvider.get().retryCall(user, device, event, position, robocallLog);
        } catch (Exception e) {
            LOGGER.error("Failed to retry robocall for rc_id: {}", robocallLog.getRcId(), e);
            // Optional: re-schedule retry here, but better to do it after checking response in notificator
        }
    }

    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(30, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
