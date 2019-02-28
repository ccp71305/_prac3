package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.application.aliasing.ChargeCodeToDescriptionLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.ChargeCodeDescriptionConfig;

import java.util.Optional;

@Singleton
public class ConfigChargeCodeToDescriptionLookup implements ChargeCodeToDescriptionLookup {
    private final ChargeCodeDescriptionConfig config;

    @Inject
    public ConfigChargeCodeToDescriptionLookup(ChargeCodeDescriptionConfig config) {
        this.config = config;
    }

    @Override
    public Optional<String> lookupChargeCodeDescription(String chargeCode) {
        return Optional.ofNullable(config.getChargeCodeToDescription().get(chargeCode));
    }
}
