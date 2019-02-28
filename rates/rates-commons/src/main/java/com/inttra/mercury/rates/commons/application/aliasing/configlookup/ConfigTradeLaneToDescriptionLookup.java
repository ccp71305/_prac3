package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.inject.Inject;
import com.inttra.mercury.rates.commons.application.aliasing.TradeLaneToDescriptionLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.TradeLaneDescriptionConfig;

import javax.inject.Singleton;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Singleton
public class ConfigTradeLaneToDescriptionLookup implements TradeLaneToDescriptionLookup {
    private final TradeLaneDescriptionConfig config;

    @Inject
    public ConfigTradeLaneToDescriptionLookup(TradeLaneDescriptionConfig config) {
        this.config = config;
    }

    @Override
    public Optional<String> lookupTradeLaneDescription(String tradeLane) {
        if (isBlank(tradeLane)) {
            return Optional.empty();
        }
        String tradeLaneCode = tradeLane.toUpperCase().trim();
        return Optional.ofNullable(config.getTradeLaneToDescription().get(tradeLaneCode));
    }
}
