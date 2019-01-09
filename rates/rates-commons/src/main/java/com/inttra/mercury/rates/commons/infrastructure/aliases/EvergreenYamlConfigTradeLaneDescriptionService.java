package com.inttra.mercury.rates.commons.infrastructure.aliases;

import com.google.inject.Inject;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import com.inttra.mercury.rates.commons.infrastructure.EvergreenTradeLaneDescriptionService;

import javax.inject.Singleton;
import java.util.Optional;

@Singleton
public class EvergreenYamlConfigTradeLaneDescriptionService implements EvergreenTradeLaneDescriptionService {
    private EvergreenAliasConfig config;

    @Inject
    public EvergreenYamlConfigTradeLaneDescriptionService(@CarrierBindings.EvergreenSpecific EvergreenAliasConfig config) {
        this.config = config;
    }

    @Override
    public Optional<String> getTradeLaneDestription(String tradeLane) {
        return Optional.ofNullable(config.getTradeLaneToDesription().get(tradeLane));
    }
}
