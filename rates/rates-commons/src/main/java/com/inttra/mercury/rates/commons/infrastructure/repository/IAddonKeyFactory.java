package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

public interface IAddonKeyFactory {
    String createHashKey(CanonicalAddon canonicalAddon);

    String createSearchHashKey(CanonicalAddon canonicalAddon);

    String createSearchHashKey(String originUnloCode, String destinationUnloCode);

    String createSearchRangeKey(CanonicalAddon canonicalAddon);
}
