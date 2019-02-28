package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.application.aliasing.ContainerCodeToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.ContainerCodeToInttraConfig;

import java.util.Optional;

@Singleton
public class ConfigContainerCodeToInttraLookup implements ContainerCodeToInttraLookup {
    private final ContainerCodeToInttraConfig config;

    @Inject
    public ConfigContainerCodeToInttraLookup(ContainerCodeToInttraConfig config) {
        this.config = config;
    }

    @Override
    public Optional<String> lookupInttraChargeCode(String containerCode) {
        return Optional.ofNullable(config.getContainerCodeToInttra().get(containerCode));
    }
}
