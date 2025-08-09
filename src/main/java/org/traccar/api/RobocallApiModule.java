package org.traccar.api;
import com.google.inject.AbstractModule;
import org.traccar.api.resource.RobocallWebhookResource;
public class RobocallApiModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(RobocallWebhookResource.class);
    }
}
