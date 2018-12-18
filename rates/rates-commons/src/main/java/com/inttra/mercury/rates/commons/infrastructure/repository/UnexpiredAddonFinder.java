package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

import java.time.LocalDate;
import java.util.List;

import static java.util.stream.Collectors.toList;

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
        return addonDao.findUpperRange(hashKey, new RangeKeyEffectiveUntil(sinceDate)).stream().collect(toList());
    }

    public List<CanonicalAddon> findUnexpiredLandAddons(String addonUnloc, LocalDate sinceDate) {
        String hashKey = addonKeyFactory.createHashAddonKey(addonUnloc);
        return addonDao.findLandUpperRange(hashKey, new RangeKeyEffectiveUntil(sinceDate)).stream().collect(toList());
    }

    public List<CanonicalAddon> findUnexpiredPortAddons(String portUnloc, LocalDate sinceDate) {
        String hashKey = addonKeyFactory.createHashPortKey(portUnloc);
        return addonDao.findUpperRange(hashKey, new RangeKeyEffectiveUntil(sinceDate)).stream().collect(toList());
    }
}
