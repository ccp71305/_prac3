package com.inttra.mercury.aw.uploads.infrastructure.clock;

import com.google.inject.Provider;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static com.google.common.base.Preconditions.checkNotNull;

public class DeterministicClockProvider implements Provider<Clock> {
    private Instant epoch;

    public DeterministicClockProvider(Instant epoch) {
        this.epoch = checkNotNull(epoch, "epoch");
    }

    @Override
    public synchronized Clock get() {
        this.epoch = epoch.plus(Duration.ofHours(1));
        return Clock.fixed(epoch, ZoneOffset.UTC);
    }
}
