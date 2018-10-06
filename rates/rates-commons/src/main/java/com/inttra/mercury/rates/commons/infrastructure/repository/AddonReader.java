package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

import java.util.Optional;

@Singleton
public class AddonReader {
    private final AddonDao addonDao;

    @Inject
    public AddonReader(AddonDao addonDao) {
        this.addonDao = addonDao;
    }

    public Optional<CanonicalAddon> loadOne(String hashKey) {
        return addonDao.findOne(hashKey);
    }
}
