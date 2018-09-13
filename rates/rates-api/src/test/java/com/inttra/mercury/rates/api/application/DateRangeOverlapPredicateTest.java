package com.inttra.mercury.rates.api.application;


import com.inttra.mercury.rates.commons.application.DateRangeOverlapPredicate;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import org.junit.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class DateRangeOverlapPredicateTest {

    @Test
    public void shouldSkipFutureRates() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        DateRangeOverlapPredicate dateRangeOverlapPredicate = new DateRangeOverlapPredicate(
                LocalDate.of(2018, 8, 1),
                LocalDate.of(2018, 8, 31)
        );

        //then
        assertThat(dateRangeOverlapPredicate.test(canonicalRate)).isFalse();
    }

    @Test
    public void shouldSkipExpiredRates() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        DateRangeOverlapPredicate dateRangeOverlapPredicate = new DateRangeOverlapPredicate(
                LocalDate.of(2018, 9, 16),
                LocalDate.of(2018, 9, 30)
        );

        //then
        assertThat(dateRangeOverlapPredicate.test(canonicalRate)).isFalse();

    }

    @Test
    public void shouldIncludeRatesFirstDayInRange() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        DateRangeOverlapPredicate dateRangeOverlapPredicate = new DateRangeOverlapPredicate(
                LocalDate.of(2018, 8, 30),
                LocalDate.of(2018, 9, 1)
        );

        //then
        assertThat(dateRangeOverlapPredicate.test(canonicalRate)).isTrue();
    }

    @Test
    public void shouldIncludeRatesLastDayInRange() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        DateRangeOverlapPredicate dateRangeOverlapPredicate = new DateRangeOverlapPredicate(
                LocalDate.of(2018, 9, 15),
                LocalDate.of(2018, 9, 30)
        );

        //then
        assertThat(dateRangeOverlapPredicate.test(canonicalRate)).isTrue();
    }

    @Test
    public void shouldIncludeRatesFullyInRange() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        DateRangeOverlapPredicate dateRangeOverlapPredicate = new DateRangeOverlapPredicate(
                LocalDate.of(2018, 9, 2),
                LocalDate.of(2018, 9, 14)
        );

        //then
        assertThat(dateRangeOverlapPredicate.test(canonicalRate)).isTrue();
    }
}