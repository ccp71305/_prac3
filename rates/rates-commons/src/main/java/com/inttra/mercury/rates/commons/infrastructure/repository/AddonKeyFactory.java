package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.common.base.Joiner;
import com.google.inject.Inject;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.specifications.CombinableAddonSpecification;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
public class AddonKeyFactory implements IAddonKeyFactory {
    private final IdFactory uniqueIdFactory;

    public static final String SEPARATOR = "|";
    public static final String NO_VALUE = "X";

    @Inject
    public AddonKeyFactory(IdFactory uniqueIdFactory) {
        this.uniqueIdFactory = uniqueIdFactory;
    }

    @Override
    public String createHashKey(CanonicalAddon canonicalAddon) {
        if (canonicalAddon.getHashKey() == null) {
            return uniqueIdFactory.get();
        }
        return canonicalAddon.getHashKey();
    }

    @Override
    public String createSearchHashKey(CanonicalAddon canonicalAddon) {
        String addonUnloCode = Optional.ofNullable(canonicalAddon.getAddOnLocation())
                .map(CanonicalLocation::getUnloCode)
                .orElse(null);
        String portUnloCode = Optional.ofNullable(canonicalAddon.getPortLocation())
                .map(CanonicalLocation::getUnloCode)
                .orElse(null);

        return createSearchHashKey(addonUnloCode, portUnloCode);
    }

    @Override
    public String createSearchHashKey(String addonUnloCode, String portUnloCode) {
        return Joiner.on(SEPARATOR).useForNull(NO_VALUE).join(addonUnloCode, portUnloCode);
    }

    @Override
    public String createSearchRangeKey(CanonicalAddon canonicalAddon) {
        return new RangeKeyEffectiveUntil(canonicalAddon.getEffectiveUntil()).getRangeKey();
    }

    @Override
    public String createHashAddonKey(CanonicalAddon canonicalAddon) {
        CanonicalLocation addOnLocation = canonicalAddon.getAddOnLocation();
        return new CombinableAddonSpecification().test(canonicalAddon) && addOnLocation != null
                ? addOnLocation.getUnloCode()
                : null;
    }

    @Override
    public String createHashAddonKey(String addonUnloc) {
        return addonUnloc;
    }

    @Override
    public String createSearchAddonKey(CanonicalAddon canonicalAddon) {
        return new CombinableAddonSpecification().test(canonicalAddon)
                ? new RangeKeyEffectiveUntil(canonicalAddon.getEffectiveUntil()).getRangeKey()
                : null;
    }
}
