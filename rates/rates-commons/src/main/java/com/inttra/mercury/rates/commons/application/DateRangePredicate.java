package com.inttra.mercury.rates.commons.application;

import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;

import java.time.LocalDate;
import java.util.function.Predicate;

public class DateRangePredicate implements Predicate<CanonicalRate> {
    private final LocalDate dateFrom;
    private final LocalDate dateTo;

    public DateRangePredicate(LocalDate dateFrom, LocalDate dateTo) {
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
    }

    @Override
    public boolean test(CanonicalRate canonicalRate) {
        LocalDate effectiveFrom = canonicalRate.getEffectiveFrom();
        LocalDate effectiveUntil = canonicalRate.getEffectiveUntil();

        // during rate invalidation end date can be set before start
        if (effectiveFrom == null || effectiveUntil == null || effectiveUntil.isBefore(effectiveFrom)) {
            return false;
        }

        return !effectiveFrom.isAfter(dateTo) && !effectiveUntil.isBefore(dateFrom);
    }
}
