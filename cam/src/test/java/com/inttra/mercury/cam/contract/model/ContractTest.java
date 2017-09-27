package com.inttra.mercury.cam.contract.model;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import static java.time.temporal.ChronoUnit.*;
import static org.assertj.core.api.Assertions.assertThat;

public class ContractTest {

    private Contract contract;

    private LocalDate now = LocalDate.now();

    @Before
    public void setUp() throws Exception {
        contract = Contract.builder()
                .effectiveFrom(now.minus(1, DAYS))
                .effectiveUntil(now.plus(1, DAYS))
                .build();
    }

    @Test
    public void isActive_shouldBeTrue_whenInTheMiddleOfRange() {
        // when
        final boolean result = contract.isActive();

        // then
        assertThat(result).isTrue();
    }

    @Test
    public void isActive_shouldBeTrue_whenEffectiveFromAndTodayAreEqual() {
        // given
        contract.setEffectiveFrom(LocalDate.now());

        // when
        final boolean result = contract.isActive();

        // then
        assertThat(result).isTrue();
    }

    @Test
    public void isActive_shouldBeTrue_whenEffectiveUntilAndTodayAreEqual() {
        // given
        contract.setEffectiveUntil(LocalDate.now());

        // when
        final boolean result = contract.isActive();

        // then
        assertThat(result).isTrue();
    }

    @Test
    public void isActive_shouldBeFalse_whenTodayBeforeRange() {
        // given
        contract.setEffectiveFrom(now.plus(1, DAYS));

        // when
        final boolean result = contract.isActive();

        // then
        assertThat(result).isFalse();
    }

    @Test
    public void isActive_shouldBeFalse_whenTodayAfterRange() {
        // given
        contract.setEffectiveUntil(now.minus(1, DAYS));

        // when
        final boolean result = contract.isActive();

        // then
        assertThat(result).isFalse();
    }
}