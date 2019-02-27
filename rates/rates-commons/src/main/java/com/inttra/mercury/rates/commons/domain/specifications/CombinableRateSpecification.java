package com.inttra.mercury.rates.commons.domain.specifications;

import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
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

        CanonicalLocation portOfDischarge = canonicalRate.getPortOfDischarge();
        CanonicalLocation portOfLoad = canonicalRate.getPortOfLoad();

        return carrier != null && Objects.equals(carrier.getScac(), CanonicalRate.EVERGREEN_SCAC)
                && (portOfLoad == null || Objects.equals(canonicalRate.getOrigin(), portOfLoad))
                && (portOfDischarge == null || Objects.equals(canonicalRate.getDestination(), portOfDischarge))
                && effectiveFrom != null && effectiveUntil != null && !effectiveUntil.isBefore(effectiveFrom);
    }
}
