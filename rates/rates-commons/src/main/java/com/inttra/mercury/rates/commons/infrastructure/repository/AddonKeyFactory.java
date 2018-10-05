package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.common.base.Joiner;
import com.google.inject.Inject;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class AddonKeyFactory implements IAddonKeyFactory {
    private final UniqueIdFactory uniqueIdFactory;

    public static final String SEPARATOR = "|";
    public static final String NO_VALUE = "X";

    @Inject
    public AddonKeyFactory(UniqueIdFactory uniqueIdFactory) {
        this.uniqueIdFactory = uniqueIdFactory;
    }

    @Override
    public String createHashKey(CanonicalAddon canonicalAddon) {
        if (canonicalAddon.getHashKey() == null) {
            return uniqueIdFactory.createUniqueId();
        }
        return canonicalAddon.getHashKey();
    }

    @Override
    public String createSearchHashKey(CanonicalAddon canonicalAddon) {
        CanonicalLocation addOnLocation = canonicalAddon.getAddOnLocation();
        CanonicalLocation portLocation = canonicalAddon.getPortLocation();
        return createSearchHashKey(addOnLocation.getUnloCode(), portLocation.getUnloCode());
    }

    @Override
    public String createSearchHashKey(String originUnloCode, String destinationUnlocCode) {
        return Joiner.on(SEPARATOR).useForNull(NO_VALUE).join(originUnloCode, destinationUnlocCode);
    }

    @Override
    public String createSearchRangeKey(CanonicalAddon canonicalAddon) {
        return new RangeKeyEffectiveUntil(canonicalAddon.getEffectiveUntil()).getRangeKey();
    }
}
