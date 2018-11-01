package com.inttra.mercury.booking.config;

import com.google.inject.AbstractModule;

import java.time.Clock;

public class SystemUTCClockModule extends AbstractModule {

    @Override
    public void configure() {
    	bind(Clock.class).toInstance(Clock.systemUTC());
    }
}
