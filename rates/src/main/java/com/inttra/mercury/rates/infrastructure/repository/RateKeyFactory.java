package com.inttra.mercury.rates.infrastructure.repository;

import com.google.common.base.Joiner;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.domain.model.Carrier;
import com.inttra.mercury.rates.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.domain.model.RateOwner;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class RateKeyFactory {
    public static final String SEPARATOR = "|";
    public static final String NO_VALUE = "X";

    String createHashKey(CanonicalRate canonicalRate) {
        RateOwner rateOwner = canonicalRate.getRateOwner();
        CanonicalLocation origin = canonicalRate.getOrigin();
        CanonicalLocation destination = canonicalRate.getDestination();
        Carrier carrier = canonicalRate.getCarrier();
        String contractNumber = canonicalRate.getContractNumber();
        String containerType = canonicalRate.getContainerType();
        String serviceName = canonicalRate.getServiceName();
        String commodityCategory = canonicalRate.getCommodityCategory();
        return Joiner.on(SEPARATOR).useForNull(NO_VALUE).join(
                rateOwner.getGlobalParentId(),
                carrier.getScac(),
                origin.getUnloCode(),
                destination.getUnloCode(),
                serviceName,
                contractNumber,
                commodityCategory,
                containerType);
    }

    String createSearchHashKey(CanonicalRate canonicalRate) {
        RateOwner rateOwner = canonicalRate.getRateOwner();
        CanonicalLocation origin = canonicalRate.getOrigin();
        CanonicalLocation destination = canonicalRate.getDestination();
        return createSearchHashKey(rateOwner.getGlobalParentId(), origin.getUnloCode(), destination.getUnloCode());
    }

    String createSearchRangeKey(CanonicalRate canonicalRate) {
        return new RangeKeyEffectiveUntil(canonicalRate.getEffectiveUntil()).getRangeKey();
    }

    String createSearchHashKey(Integer globalParentId, String originUnloCode, String destinationUnloCode) {
        return Joiner.on(SEPARATOR).useForNull(NO_VALUE).join(globalParentId, originUnloCode, destinationUnloCode);
    }
}
