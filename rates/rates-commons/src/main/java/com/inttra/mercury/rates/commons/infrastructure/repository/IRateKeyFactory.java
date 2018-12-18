package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;

public interface IRateKeyFactory {
    String createHashKey(CanonicalRate canonicalRate);

    String createSearchHashKey(CanonicalRate canonicalRate);

    String createSearchHashKey(Integer globalParentId, String originUnloCode, String destinationUnloCode);

    String createSearchRangeKey(CanonicalRate canonicalRate);

    String createEvergreenSearchHashKey(CanonicalRate canonicalRate);

    String createEvergreenSearchHashKey(Integer globalParentId, String originUnloCode, String destinationUnloCode);

    String createEvergreenSearchRangeKey(CanonicalRate canonicalRate);
}
