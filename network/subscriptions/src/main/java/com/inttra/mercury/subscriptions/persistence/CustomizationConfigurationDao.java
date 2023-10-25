package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.subscriptions.model.CustomizationConfiguration;

import jakarta.inject.Inject;
import java.util.List;

public class CustomizationConfigurationDao {

    private final CustomizationConfigurationMapper mapper;

    @Inject
    public CustomizationConfigurationDao(CustomizationConfigurationMapper mapper) {
        this.mapper = mapper;
    }

    public List<CustomizationConfiguration> findCustomizations(String subscriptionIdentifier, String module, String context) {
        return mapper.findCustomizations(subscriptionIdentifier, module, context);
    }

}
