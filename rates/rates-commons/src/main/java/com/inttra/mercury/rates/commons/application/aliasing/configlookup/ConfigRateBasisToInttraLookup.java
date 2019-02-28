package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.application.aliasing.RateBasisToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.RateBasisToInttraConfig;

import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Singleton
public class ConfigRateBasisToInttraLookup implements RateBasisToInttraLookup {
    private final RateBasisToInttraConfig config;

    @Inject
    public ConfigRateBasisToInttraLookup(RateBasisToInttraConfig config) {
        this.config = config;
    }

    @Override
    public Optional<String> lookupInttraRateBasis(String rateBasis) {
        if (isBlank(rateBasis)) {
            return Optional.empty();
        }
        String rateBasisUpperCase = rateBasis.toUpperCase();
        return Optional.ofNullable(config.getRateBasisToInttra().get(rateBasisUpperCase));
    }
}
