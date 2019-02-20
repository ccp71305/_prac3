package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Singleton
public class UnexpiredAddonFinder {
    private final AddonDao addonDao;
    private final IAddonKeyFactory addonKeyFactory;

    @Inject
    public UnexpiredAddonFinder(AddonDao addonDao, IAddonKeyFactory addonKeyFactory) {
        this.addonDao = addonDao;
        this.addonKeyFactory = addonKeyFactory;
    }

    public List<CanonicalAddon> findUnexpiredAddons(String landUnloc, String portUnloc, LocalDate sinceDate) {
        String hashKey = addonKeyFactory.createSearchHashKey(landUnloc, portUnloc);
        return new ArrayList<>(addonDao.findUpperRange(hashKey, new RangeKeyEffectiveUntil(sinceDate)));
    }

    public List<CanonicalAddon> findUnexpiredLandAddons(String addonUnloc, LocalDate sinceDate) {
        String hashKey = addonKeyFactory.createHashAddonKey(addonUnloc);
        return new ArrayList<>(addonDao.findLandUpperRange(hashKey, new RangeKeyEffectiveUntil(sinceDate)));
    }
}
