package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.application.aliasing.UnlocCodeToAliasLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.UnlocCodeToAliasConfig;

import java.util.Optional;

@Singleton
public class ConfigUnlocCodeToAliasLookup implements UnlocCodeToAliasLookup {
    private final UnlocCodeToAliasConfig config;

    @Inject
    public ConfigUnlocCodeToAliasLookup(UnlocCodeToAliasConfig config) {
        this.config = config;
    }

    @Override
    public Optional<String> lookupUnlocCodeAlias(String unlocCode) {
        return Optional.ofNullable(config.getUnlocCodeToAlias().get(unlocCode));
    }
}
