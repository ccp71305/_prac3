package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

@Singleton
public class ThrottledAddonSaver {
    private final IAddonKeyFactory addonKeyFactory;
    private final ThrottledAddonWriter throttledAddonWriter;

    @Inject
    ThrottledAddonSaver(IAddonKeyFactory addonKeyFactory, ThrottledAddonWriter throttledAddonWriter) {
        this.addonKeyFactory = addonKeyFactory;
        this.throttledAddonWriter = throttledAddonWriter;
    }

    void save(CanonicalAddon canonicalAddon) {
        canonicalAddon.assignKeys(addonKeyFactory);
        throttledAddonWriter.write(canonicalAddon);
    }
}
