package com.inttra.mercury.booking.bridge.config;

import com.google.inject.AbstractModule;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BookingBridgeApplicationModule extends AbstractModule {

    private Environment environment;
    public BookingBridgeApplicationModule(Environment environment) {
        this.environment =  environment;
    }
    @Override
    protected void configure() {
    }
}
