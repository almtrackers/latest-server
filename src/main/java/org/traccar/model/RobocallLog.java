package org.traccar.model;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;;
import java.util.Date;
import org.traccar.storage.StorageName;
@StorageName("tc_robocall_logs")
@Entity
@Table(name = "tc_robocall_logs")
public class RobocallLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "rc_id")
    private String rcId;

    @Column(name = "call_to")
    private String callTo;

    @Column(name = "voice_id")
    private String voiceId;

    @Column(name = "vehicle_number")
    private String vehicleNumber;

    @Column(name = "call_status")
    private String callStatus;

    @Column(name = "dtmf")
    private String dtmf;

    @Column(name = "retry_count")
    private int retryCount;

    @Column(name = "duration")
    private int duration;
    @Column(name = "device_id")
    private long deviceId;
    @Column(name = "event_id")
    private long eventId;
    @Column(name = "user_id")
    private long userId;
    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
    @Column(name = "updated_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;
    @Column(name = "next_retry_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date nextRetryAt;
    @Column(name = "error_message")
    private String errorMessage;
    // Getter and setter
    public String getErrorMessage() {
        return errorMessage;
    }
    public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
}
    // Getters and Setters
    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }
    public String getRcId() {
        return rcId;
    }
    public void setRcId(String rcId) {
        this.rcId = rcId;
    }
    public String getCallTo() {
        return callTo;
    }
    public void setCallTo(String callTo) {
        this.callTo = callTo;
    }
    public String getVoiceId() {
        return voiceId;
    }
    public void setVoiceId(String voiceId) {
        this.voiceId = voiceId;
    }
    public String getVehicleNumber() {
        return vehicleNumber;
    }
    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }
    public String getCallStatus() {
        return callStatus;
    }
    public void setCallStatus(String callStatus) {
        this.callStatus = callStatus;
    }

    public String getDtmf() {
        return dtmf;
    }

    public void setDtmf(String dtmf) {
        this.dtmf = dtmf;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    public long getEventId() {
        return eventId;
    }

    public void setEventId(long eventId) {
        this.eventId = eventId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Date getNextRetryAt() {
        return nextRetryAt;
    }

    public void setNextRetryAt(Date nextRetryAt) {
        this.nextRetryAt = nextRetryAt;
    }
}
