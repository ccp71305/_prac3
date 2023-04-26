package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.subscriptions.model.SubscriptionCustomizationConfiguration;

import javax.inject.Inject;
import java.util.List;

public class SubscriptionCustomizationConfigurationRepository {

    private final SubscriptionCustomizationConfigurationMapper mapper;

    @Inject
    public SubscriptionCustomizationConfigurationRepository(SubscriptionCustomizationConfigurationMapper mapper) {
        this.mapper = mapper;
    }

    public List<SubscriptionCustomizationConfiguration> findCustomizationsByTypeModuleContext(String subscriptionType, String module, String context) {
        return mapper.findCustomizationsByTypeModuleContext(subscriptionType, module, context);
    }

    public boolean isCustomizationExist(String name) {
        return mapper.getCustomizationByName(name).size() > 0;
    }
}
