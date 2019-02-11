package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.infrastructure.AddonRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Singleton
public class AddonRepositoryFacade implements AddonRepository {
    private final AddonSaver addonSaver;
    private final BatchAddonSaver batchAddonSaver;
    private final ThrottledAddonSaver throttledAddonSaver;
    private final AddonReader addonReader;
    private final UnexpiredAddonFinder unexpiredAddonFinder;

    @Inject
    public AddonRepositoryFacade(AddonSaver addonSaver,
                                 BatchAddonSaver batchAddonSaver,
                                 ThrottledAddonSaver throttledAddonSaver,
                                 AddonReader addonReader,
                                 UnexpiredAddonFinder unexpiredAddonFinder) {
        this.addonSaver = addonSaver;
        this.batchAddonSaver = batchAddonSaver;
        this.throttledAddonSaver = throttledAddonSaver;
        this.addonReader = addonReader;
        this.unexpiredAddonFinder = unexpiredAddonFinder;
    }

    @Override
    public void saveThrottled(CanonicalAddon addon) {
        throttledAddonSaver.save(addon);
    }

    @Override
    public CanonicalAddon save(CanonicalAddon addon) {
        return addonSaver.save(addon);
    }

    @Override
    public List<CanonicalAddon> saveBatch(List<CanonicalAddon> addons) {
        return batchAddonSaver.batchSave(addons);
    }

    @Override
    public Optional<CanonicalAddon> loadOne(String hashKey) {
        return addonReader.loadOne(hashKey);
    }

    @Override
    public List<CanonicalAddon> findUnexpired(String addonUnloc, String portUnloc, LocalDate sinceDate) {
        return unexpiredAddonFinder.findUnexpiredAddons(addonUnloc, portUnloc, sinceDate);
    }

    @Override
    public List<CanonicalAddon> findLandUnexpired(String addonUnloc, LocalDate sinceDate) {
        return unexpiredAddonFinder.findUnexpiredLandAddons(addonUnloc, sinceDate);
    }

    @Override
    public List<CanonicalAddon> findPortUnexpired(String portUnloc, LocalDate sinceDate) {
        return unexpiredAddonFinder.findUnexpiredPortAddons(portUnloc, sinceDate);
    }
}
