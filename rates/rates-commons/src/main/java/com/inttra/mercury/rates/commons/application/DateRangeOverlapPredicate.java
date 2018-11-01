package com.inttra.mercury.rates.commons.application;

import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;

import java.time.LocalDate;
import java.util.function.Predicate;

public class DateRangeOverlapPredicate implements Predicate<CanonicalRate> {
    private final LocalDate dateFrom;
    private final LocalDate dateTo;

    public DateRangeOverlapPredicate(LocalDate dateFrom, LocalDate dateTo) {
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
    }

    @Override
    public boolean test(CanonicalRate canonicalRate) {
        LocalDate effectiveFrom = canonicalRate.getEffectiveFrom();
        LocalDate effectiveUntil = canonicalRate.getEffectiveUntil();
        if (isTerminatingRange()) {
            return !effectiveFrom.isAfter(dateFrom) && !effectiveUntil.isBefore(dateFrom);
        }
        return !effectiveFrom.isAfter(dateTo) && !effectiveUntil.isBefore(dateFrom);
    }

    private boolean isTerminatingRange() {
        return dateFrom.isAfter(dateTo);
    }
}
