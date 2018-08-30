package com.inttra.mercury.rates.api.application;


import com.inttra.mercury.rates.commons.application.DateRangePredicate;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import org.junit.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class DateRangePredicateTest {

    @Test
    public void shouldSkipFutureRates() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        DateRangePredicate dateRangePredicate = new DateRangePredicate(
                LocalDate.of(2018, 8, 1),
                LocalDate.of(2018, 8, 31)
        );

        //then
        assertThat(dateRangePredicate.test(canonicalRate)).isFalse();
    }

    @Test
    public void shouldSkipExpiredRates() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        DateRangePredicate dateRangePredicate = new DateRangePredicate(
                LocalDate.of(2018, 9, 16),
                LocalDate.of(2018, 9, 30)
        );

        //then
        assertThat(dateRangePredicate.test(canonicalRate)).isFalse();

    }

    @Test
    public void shouldIncludeRatesFirstDayInRange() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        DateRangePredicate dateRangePredicate = new DateRangePredicate(
                LocalDate.of(2018, 8, 30),
                LocalDate.of(2018, 9, 1)
        );

        //then
        assertThat(dateRangePredicate.test(canonicalRate)).isTrue();
    }

    @Test
    public void shouldIncludeRatesLastDayInRange() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        DateRangePredicate dateRangePredicate = new DateRangePredicate(
                LocalDate.of(2018, 9, 15),
                LocalDate.of(2018, 9, 30)
        );

        //then
        assertThat(dateRangePredicate.test(canonicalRate)).isTrue();
    }

    @Test
    public void shouldIncludeRatesFullyInRange() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2018, 9, 1))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        DateRangePredicate dateRangePredicate = new DateRangePredicate(
                LocalDate.of(2018, 9, 2),
                LocalDate.of(2018, 9, 14)
        );

        //then
        assertThat(dateRangePredicate.test(canonicalRate)).isTrue();
    }

    @Test
    public void shouldSkipInvalidRange() {
        //given
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2018, 10, 15))
                .effectiveUntil(LocalDate.of(2018, 9, 15))
                .build();

        //when
        DateRangePredicate dateRangePredicate = new DateRangePredicate(
                LocalDate.of(2018, 9, 2),
                LocalDate.of(2018, 10, 15)
        );

        //then
        assertThat(dateRangePredicate.test(canonicalRate)).isFalse();
    }
}