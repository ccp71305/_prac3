package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

@Singleton
class ThrottledAddonSaver {
    private final IAddonKeyFactory addonKeyFactory;
    private final ThrottledWriter<CanonicalAddon> throttledAddonWriter;

    @Inject
    ThrottledAddonSaver(IAddonKeyFactory addonKeyFactory, ThrottledWriter<CanonicalAddon> throttledAddonWriter) {
        this.addonKeyFactory = addonKeyFactory;
        this.throttledAddonWriter = throttledAddonWriter;
    }

    void save(CanonicalAddon canonicalAddon) {
        canonicalAddon.assignKeys(addonKeyFactory);
        throttledAddonWriter.write(canonicalAddon);
    }
}
