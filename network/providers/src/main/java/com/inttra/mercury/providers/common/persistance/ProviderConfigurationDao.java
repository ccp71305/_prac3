package com.inttra.mercury.providers.common.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.providers.common.model.ProviderConfiguration;
import com.inttra.mercury.providers.common.model.ProviderType;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Slf4j
public class ProviderConfigurationDao {

    private ProviderConfigurationMapper mapper;

    @Inject
    public ProviderConfigurationDao(ProviderConfigurationMapper mapper) {
        this.mapper = mapper;
    }

    public List<ProviderConfiguration> getProviderConfigurations(@NotNull ProviderType providerType) {
        return mapper.getProviderConfigurations(providerType.name());
    }

    public List<ProviderConfiguration> getProviderConfigurationsByProviderId(@NotNull ProviderType providerType, int providerId) {
        return mapper.getProviderConfigurationsByProviderId(providerType.name(), providerId);
    }

}
