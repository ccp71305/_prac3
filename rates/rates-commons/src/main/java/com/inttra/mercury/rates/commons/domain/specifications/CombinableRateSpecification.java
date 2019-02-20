package com.inttra.mercury.rates.commons.domain.specifications;

import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Carrier;

import java.time.LocalDate;
import java.util.Objects;
import java.util.function.Predicate;

public class CombinableRateSpecification implements Predicate<CanonicalRate> {
    @Override
    public boolean test(CanonicalRate canonicalRate) {
        LocalDate effectiveFrom = canonicalRate.getEffectiveFrom();
        LocalDate effectiveUntil = canonicalRate.getEffectiveUntil();

        Carrier carrier = canonicalRate.getCarrier();

        return carrier != null && Objects.equals(carrier.getScac(), CanonicalRate.EVERGREEN_SCAC)
                && Objects.equals(canonicalRate.getOrigin(), canonicalRate.getPortOfLoad())
                && Objects.equals(canonicalRate.getDestination(), canonicalRate.getPortOfDischarge())
                && effectiveFrom != null && effectiveUntil != null && !effectiveUntil.isBefore(effectiveFrom);
    }
}
