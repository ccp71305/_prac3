package com.inttra.mercury.cfast.dashboards.core;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

public class MutableClock extends Clock {
    private Clock clock;

    public MutableClock(Clock clock) {
        this.clock = clock;
    }

    public void offset(Duration duration) {
        clock = Clock.offset(clock, duration);
    }

    @Override
    public ZoneId getZone() {
        return clock.getZone();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return clock.withZone(zone);
    }

    @Override
    public Instant instant() {
        return clock.instant();
    }
}