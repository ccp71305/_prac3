package com.inttra.mercury.rates.api.application.search;

import com.inttra.mercury.rates.api.domain.model.CanonicalRate;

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
    public boolean test(CanonicalRate o) {
        LocalDate effectiveFrom = o.getEffectiveFrom();
        LocalDate effectiveUntil = o.getEffectiveUntil();

        // during rate invalidation end date can be set before start
        if (effectiveFrom == null || effectiveUntil == null || effectiveUntil.isBefore(effectiveFrom)) {
            return false;
        }

        return !effectiveFrom.isAfter(dateTo) && !effectiveUntil.isBefore(dateFrom);
    }
}
