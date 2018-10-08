package com.inttra.mercury.rates.api.application;


import com.inttra.mercury.rates.commons.application.AddonDateRangeOverlapPredicate;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import org.junit.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class AddonDateRangeOverlapPredicateTest {

    @Test
    public void shouldSkipFutureAddons() {
        //given
        CanonicalAddon canonicalAddon = CanonicalAddon.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        AddonDateRangeOverlapPredicate dateRangeOverlapPredicate = new AddonDateRangeOverlapPredicate(
                LocalDate.of(2018, 8, 1),
                LocalDate.of(2018, 8, 31)
        );

        //then
        assertThat(dateRangeOverlapPredicate.test(canonicalAddon)).isFalse();
    }

    @Test
    public void shouldSkipExpiredAddons() {
        //given
        CanonicalAddon canonicalAddon = CanonicalAddon.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        AddonDateRangeOverlapPredicate dateRangeOverlapPredicate = new AddonDateRangeOverlapPredicate(
                LocalDate.of(2018, 9, 16),
                LocalDate.of(2018, 9, 30)
        );

        //then
        assertThat(dateRangeOverlapPredicate.test(canonicalAddon)).isFalse();

    }

    @Test
    public void shouldIncludeAddonsFirstDayInRange() {
        //given
        CanonicalAddon canonicalAddon = CanonicalAddon.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        AddonDateRangeOverlapPredicate dateRangeOverlapPredicate = new AddonDateRangeOverlapPredicate(
                LocalDate.of(2018, 8, 30),
                LocalDate.of(2018, 9, 1)
        );

        //then
        assertThat(dateRangeOverlapPredicate.test(canonicalAddon)).isTrue();
    }

    @Test
    public void shouldIncludeAddonsLastDayInRange() {
        //given
        CanonicalAddon canonicalAddon = CanonicalAddon.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        AddonDateRangeOverlapPredicate dateRangeOverlapPredicate = new AddonDateRangeOverlapPredicate(
                LocalDate.of(2018, 9, 15),
                LocalDate.of(2018, 9, 30)
        );

        //then
        assertThat(dateRangeOverlapPredicate.test(canonicalAddon)).isTrue();
    }

    @Test
    public void shouldIncludeAddonsFullyInRange() {
        //given
        CanonicalAddon canonicalAddon = CanonicalAddon.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        AddonDateRangeOverlapPredicate dateRangeOverlapPredicate = new AddonDateRangeOverlapPredicate(
                LocalDate.of(2018, 9, 2),
                LocalDate.of(2018, 9, 14)
        );

        //then
        assertThat(dateRangeOverlapPredicate.test(canonicalAddon)).isTrue();
    }
}