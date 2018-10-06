package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

import java.util.List;

@Singleton
public class BatchAddonSaver {
    private final IAddonKeyFactory addonKeyFactory;
    private final AddonDao addonDao;

    @Inject
    public BatchAddonSaver(IAddonKeyFactory addonKeyFactory, AddonDao addonDao) {
        this.addonKeyFactory = addonKeyFactory;
        this.addonDao = addonDao;
    }

    List<CanonicalAddon> batchSave(List<CanonicalAddon> addons) {
        addons.forEach(addon -> {
            addon.assignKeys(addonKeyFactory);
            addon.setVersion(1);
        });
        return addonDao.saveAll(addons);
    }
}
