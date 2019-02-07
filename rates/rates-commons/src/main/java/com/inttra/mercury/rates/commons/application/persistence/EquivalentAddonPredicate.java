package com.inttra.mercury.rates.commons.application.persistence;

import com.inttra.mercury.rates.commons.application.AddonDateRangeOverlapPredicate;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;

import java.util.Objects;
import java.util.function.Predicate;

public class EquivalentAddonPredicate implements Predicate<CanonicalAddon> {
    private final CanonicalAddon canonicalAddon;
    private final AddonDateRangeOverlapPredicate dateRangeOverlapPredicate;

    EquivalentAddonPredicate(CanonicalAddon canonicalAddon) {
        this.canonicalAddon = canonicalAddon;
        dateRangeOverlapPredicate = new AddonDateRangeOverlapPredicate(canonicalAddon.getEffectiveFrom(),
                canonicalAddon.getEffectiveUntil());
    }

    @Override
    public boolean test(CanonicalAddon addon) {
        return addon.isValid() && dateRangeOverlapPredicate.test(addon)
                && isSameLocation(canonicalAddon.getAddOnLocation(), addon.getAddOnLocation())
                && isSameLocation(canonicalAddon.getPortLocation(), addon.getPortLocation())
                && Objects.equals(canonicalAddon.getContainerType(), addon.getContainerType())
                && Objects.equals(canonicalAddon.getTransMode(), addon.getTransMode())
                && Objects.equals(canonicalAddon.getServiceMode(), addon.getServiceMode())
                && Objects.equals(canonicalAddon.getServiceName(), addon.getServiceName())
                && Objects.equals(canonicalAddon.getTradeLane(), addon.getTradeLane());
    }

    private boolean isSameLocation(CanonicalLocation location1, CanonicalLocation location2) {
        return location1 != null && location2 != null
                && Objects.equals(location1.getUnloCode(), location2.getUnloCode());
    }
}