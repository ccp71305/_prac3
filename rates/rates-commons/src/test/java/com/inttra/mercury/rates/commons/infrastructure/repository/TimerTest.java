package com.inttra.mercury.rates.commons.infrastructure.repository;

import org.junit.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

public class TimerTest {
    private final Clock clock = Clock.fixed(Instant.parse("2018-08-06T10:15:30.001Z"), ZoneOffset.UTC);

    @Test
    public void shouldCreateExpiredTimer() {
        //given
        Timer timer = Timer.createExpiredTimer(clock, Duration.ofMinutes(5));

        //when
        boolean hasExpired = timer.hasExpired();

        //then
        assertThat(hasExpired).isTrue();
    }

    @Test
    public void shouldNotBeExpiredAfterReset() {
        //given
        Timer timer = Timer.createExpiredTimer(clock, Duration.ofMinutes(5));

        //when
        timer.reset();

        //then
        assertThat(timer.hasExpired()).isFalse();
    }

    @Test
    public void shouldNotBeExpired() {
        //given
        Timer timer = new Timer(clock, Duration.ofMinutes(5), LocalDateTime.now(clock));

        //when
        boolean hasExpired = timer.hasExpired();

        //then
        assertThat(hasExpired).isFalse();
    }

    @Test
    public void shouldBeExpired() {
        //given
        Timer timer = new Timer(clock, Duration.ofMinutes(5), LocalDateTime.now(clock).plus(Duration.ofMinutes(6)));

        //when
        boolean hasExpired = timer.hasExpired();

        //then
        assertThat(hasExpired).isTrue();
    }
}
