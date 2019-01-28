package com.inttra.mercury.rates.commons.infrastructure.aliases;

import com.google.inject.Inject;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import com.inttra.mercury.rates.commons.infrastructure.EvergreenTradeLaneDescriptionService;

import javax.inject.Singleton;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Singleton
public class EvergreenYamlConfigTradeLaneDescriptionService implements EvergreenTradeLaneDescriptionService {
    private EvergreenAliasConfig config;

    @Inject
    public EvergreenYamlConfigTradeLaneDescriptionService(@CarrierBindings.EvergreenSpecific EvergreenAliasConfig config) {
        this.config = config;
    }

    @Override
    public Optional<String> getTradeLaneDescription(String tradeLane) {
        if (isBlank(tradeLane)) {
            return Optional.empty();
        }
        String tradeLaneCode = tradeLane.toUpperCase().trim();
        return Optional.ofNullable(config.getTradeLaneToDesription().get(tradeLaneCode));
    }
}
