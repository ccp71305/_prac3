package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

@Singleton
public class AddonSaver {
    private final AddonDao addonDao;
    private final IAddonKeyFactory addonKeyFactory;

    @Inject
    public AddonSaver(AddonDao addonDao, IAddonKeyFactory addonKeyFactory) {
        this.addonDao = addonDao;
        this.addonKeyFactory = addonKeyFactory;
    }

    CanonicalAddon save(CanonicalAddon addon) {
        addon.assignKeys(addonKeyFactory);
        return addonDao.save(addon);
    }
}
