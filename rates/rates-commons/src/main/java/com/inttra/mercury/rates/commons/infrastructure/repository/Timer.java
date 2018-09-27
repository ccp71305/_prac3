package com.inttra.mercury.rates.commons.infrastructure.repository;

import lombok.AllArgsConstructor;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

@AllArgsConstructor
public class Timer {
    private final Clock clock;
    private final Duration duration;
    private LocalDateTime startTime;

    public static Timer createExpiredTimer(Clock clock, Duration duration) {
        return new Timer(clock, duration, LocalDateTime.now(clock).minus(duration));
    }

    boolean hasExpired() {
        Duration timePassed = Duration.between(LocalDateTime.now(clock), startTime).abs();
        return timePassed.compareTo(duration) >= 0;
    }

    void reset() {
        this.startTime = LocalDateTime.now(clock);
    }
}
