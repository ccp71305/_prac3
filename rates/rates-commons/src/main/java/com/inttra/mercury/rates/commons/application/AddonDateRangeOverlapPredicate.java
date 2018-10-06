package com.inttra.mercury.rates.commons.application;

import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

import java.time.LocalDate;
import java.util.function.Predicate;

public class AddonDateRangeOverlapPredicate implements Predicate<CanonicalAddon> {
    private final LocalDate dateFrom;
    private final LocalDate dateTo;

    public AddonDateRangeOverlapPredicate(LocalDate dateFrom, LocalDate dateTo) {
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
    }

    @Override
    public boolean test(CanonicalAddon canonicalAddon) {
        LocalDate effectiveFrom = canonicalAddon.getEffectiveFrom();
        LocalDate effectiveUntil = canonicalAddon.getEffectiveUntil();

        return !effectiveFrom.isAfter(dateTo) && !effectiveUntil.isBefore(dateFrom);
    }
}
