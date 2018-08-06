package com.inttra.mercury.rates.infrastructure.repository;

import com.google.common.base.Joiner;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.domain.model.Location;
import com.inttra.mercury.rates.domain.model.RateOwner;
import com.inttra.mercury.rates.infrastructure.UniqueIdFactory;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class RateKeyFactory {
    public static final String SEPARATOR = "_";

    private final UniqueIdFactory uniqueIdFactory;

    @Inject
    public RateKeyFactory(UniqueIdFactory uniqueIdFactory) {
        this.uniqueIdFactory = uniqueIdFactory;
    }

    public enum ValidityMarker {
        VALID("V"), INVALID("X");
        private final String symbol;

        ValidityMarker(String symbol) {
            this.symbol = symbol;
        }
    }

    String createHashKey(CanonicalRate canonicalRate) {
        ValidityMarker validityMarker = canonicalRate.isValid() ? ValidityMarker.VALID : ValidityMarker.INVALID;
        RateOwner rateOwner = canonicalRate.getRateOwner();
        Location origin = canonicalRate.getOrigin();
        Location destination = canonicalRate.getDestination();
        return createHashKey(validityMarker, rateOwner.getGlobalParentId(), origin.getLocationId(), destination.getLocationId());
    }

    private static String createHashKey(ValidityMarker validityMarker, int globalRateOwnerId, int originLocationId, int destinationLocationId) {
        return Joiner.on(SEPARATOR).join(validityMarker.symbol, globalRateOwnerId, originLocationId, destinationLocationId);
    }

    String createRangeKey(CanonicalRate canonicalRate) {
        RangeKeyStartFrom rangeKeyStartFrom = new RangeKeyStartFrom(canonicalRate.getEffectiveDate());
        return rangeKeyStartFrom.getRangeKeyPrefix() + SEPARATOR + uniqueIdFactory.createUniqueId();
    }
}
