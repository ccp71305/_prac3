package com.inttra.mercury.rates.commons.domain.specifications;

import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

import java.time.LocalDate;
import java.util.function.Predicate;

public class CombinableAddonSpecification implements Predicate<CanonicalAddon> {
    @Override
    public boolean test(CanonicalAddon canonicalAddon) {
        LocalDate effectiveFrom = canonicalAddon.getEffectiveFrom();
        LocalDate effectiveUntil = canonicalAddon.getEffectiveUntil();
        return effectiveFrom != null && effectiveUntil != null && !effectiveUntil.isBefore(effectiveFrom);
    }
}
