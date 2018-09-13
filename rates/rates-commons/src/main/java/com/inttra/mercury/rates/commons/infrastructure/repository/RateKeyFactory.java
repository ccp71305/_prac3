package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.common.base.Joiner;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class RateKeyFactory implements IRateKeyFactory {
    private final UniqueIdFactory uniqueIdFactory;

    public static final String SEPARATOR = "|";
    public static final String NO_VALUE = "X";

    @Inject
    public RateKeyFactory(UniqueIdFactory uniqueIdFactory) {
        this.uniqueIdFactory = uniqueIdFactory;
    }

    @Override
    public String createHashKey(CanonicalRate canonicalRate) {
        if (canonicalRate.getHashKey() == null) {
            return uniqueIdFactory.createUniqueId();
        }
        return canonicalRate.getHashKey();
    }

    @Override
    public String createSearchHashKey(CanonicalRate canonicalRate) {
        RateOwner rateOwner = canonicalRate.getRateOwner();
        CanonicalLocation origin = canonicalRate.getOrigin();
        CanonicalLocation destination = canonicalRate.getDestination();
        return createSearchHashKey(rateOwner.getGlobalParentId(), origin.getUnloCode(), destination.getUnloCode());
    }

    public String createSearchHashKey(Integer globalParentId, String originUnloCode, String destinationUnloCode) {
        return Joiner.on(SEPARATOR).useForNull(NO_VALUE).join(globalParentId, originUnloCode, destinationUnloCode);
    }

    @Override
    public String createSearchRangeKey(CanonicalRate canonicalRate) {
        return new RangeKeyEffectiveUntil(canonicalRate.getEffectiveUntil()).getRangeKey();
    }
}
