package com.inttra.mercury.booking;

import com.google.inject.AbstractModule;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class FixedTimeUTCClockModule extends AbstractModule {

    @Override
    public void configure() {
    	bind(Clock.class).toInstance(Clock.fixed(OffsetDateTime.now().toInstant(), ZoneOffset.UTC.normalized()));
    }

}
