package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.common.base.Joiner;
import com.google.inject.Inject;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import com.inttra.mercury.rates.commons.domain.specifications.CombinableRateSpecification;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
public class RateKeyFactory implements IRateKeyFactory {
    private static final String SEPARATOR = "|";
    private static final String NO_VALUE = "X";

    private final IdFactory uniqueIdFactory;

    @Inject
    public RateKeyFactory(IdFactory uniqueIdFactory) {
        this.uniqueIdFactory = uniqueIdFactory;
    }

    @Override
    public String createHashKey(CanonicalRate canonicalRate) {
        if (canonicalRate.getHashKey() == null) {
            return uniqueIdFactory.get();
        }
        return canonicalRate.getHashKey();
    }

    @Override
    public String createSearchHashKey(CanonicalRate canonicalRate) {
        Integer globalParentId = Optional.ofNullable(canonicalRate.getRateOwner())
                .map(RateOwner::getGlobalParentId)
                .orElse(null);
        String originUnloCode = Optional.ofNullable(canonicalRate.getOrigin())
                .map(CanonicalLocation::getUnloCode)
                .orElse(null);
        String destinationUnloCode = Optional.ofNullable(canonicalRate.getDestination())
                .map(CanonicalLocation::getUnloCode)
                .orElse(null);
        return createSearchHashKey(globalParentId, originUnloCode, destinationUnloCode);
    }

    @Override
    public String createSearchHashKey(Integer globalParentId, String originUnloCode, String destinationUnloCode) {
        return Joiner.on(SEPARATOR).useForNull(NO_VALUE).join(globalParentId, originUnloCode, destinationUnloCode);
    }

    @Override
    public String createSearchRangeKey(CanonicalRate canonicalRate) {
        return new RangeKeyEffectiveUntil(canonicalRate.getEffectiveUntil()).getRangeKey();
    }

    @Override
    public String createEvergreenSearchHashKey(CanonicalRate canonicalRate) {
        Integer globalParentId = Optional.ofNullable(canonicalRate.getRateOwner())
                .map(RateOwner::getGlobalParentId)
                .orElse(null);
        String originUnloCode = Optional.ofNullable(canonicalRate.getOrigin())
                .map(CanonicalLocation::getUnloCode)
                .orElse(null);
        String destinationUnloCode = Optional.ofNullable(canonicalRate.getDestination())
                .map(CanonicalLocation::getUnloCode)
                .orElse(null);

        return new CombinableRateSpecification().test(canonicalRate)
                ? createEvergreenSearchHashKey(globalParentId, originUnloCode, destinationUnloCode)
                : null;
    }

    @Override
    public String createEvergreenSearchHashKey(Integer globalParentId, String originUnloCode,
                                               String destinationUnloCode) {
        return Joiner.on(SEPARATOR).useForNull(NO_VALUE).join(globalParentId, originUnloCode, destinationUnloCode);
    }

    @Override
    public String createEvergreenSearchRangeKey(CanonicalRate canonicalRate) {
        return new CombinableRateSpecification().test(canonicalRate)
                ? new RangeKeyEffectiveUntil(canonicalRate.getEffectiveUntil()).getRangeKey()
                : null;
    }
}
