package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.subscriptions.model.CustomizationConfiguration;

import javax.inject.Inject;
import java.util.List;

public class CustomizationConfigurationDAO {

    private final CustomizationConfigurationMapper mapper;

    @Inject
    public CustomizationConfigurationDAO(CustomizationConfigurationMapper mapper) {
        this.mapper = mapper;
    }

    public List<CustomizationConfiguration> findCustomizations(String subscriptionIdentifier, String module, String context) {
        return mapper.findCustomizations(subscriptionIdentifier, module, context);
    }

    public List<String> findCustomizations() {
        return mapper.findCustomizations();
    }

}
