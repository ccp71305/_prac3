package com.inttra.mercury.rates.commons.infrastructure.aliases;

import com.google.inject.Inject;
import com.inttra.mercury.rates.commons.infrastructure.AliasService;

import javax.inject.Singleton;
import java.util.Optional;

@Singleton
public class MaerskAliasService implements AliasService {
    private AliasConfig config;

    @Inject
    public MaerskAliasService(AliasConfig config) {
        this.config = config;
    }

    @Override
    public Optional<Integer> getCompanyIdByName(String name) {
        return Optional.ofNullable(config.getCompanyNameToId().get(name));
    }

    @Override
    public Optional<String> getUnlocCodeByAlias(String unlocCode) {
        return Optional.ofNullable(config.getLocationToUnlocCode().get(unlocCode));
    }

    @Override
    public Optional<String> getChargeCodeDescription(String chargeCode) {
        return Optional.ofNullable(config.getChargeCodeToDescription().get(chargeCode));
    }

    @Override
    public Optional<String> getContainerCode(String containerCode) {
        return Optional.ofNullable(config.getContainerCodeToInttraCode().get(containerCode));
    }
}
