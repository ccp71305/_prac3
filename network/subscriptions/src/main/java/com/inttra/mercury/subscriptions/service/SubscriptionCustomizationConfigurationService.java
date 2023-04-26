package com.inttra.mercury.subscriptions.service;


import com.inttra.mercury.subscriptions.model.SubscriptionCustomizationConfiguration;
import com.inttra.mercury.subscriptions.persistence.SubscriptionCustomizationConfigurationRepository;

import javax.inject.Inject;
import java.util.List;

public class SubscriptionCustomizationConfigurationService {

    private final SubscriptionCustomizationConfigurationRepository subscriptionCustomizationConfigurationRepository;

    @Inject
    public SubscriptionCustomizationConfigurationService(
            SubscriptionCustomizationConfigurationRepository subscriptionCustomizationConfigurationRepository) {
        this.subscriptionCustomizationConfigurationRepository = subscriptionCustomizationConfigurationRepository;
    }

    public List<SubscriptionCustomizationConfiguration> findCustomizationsByTypeModuleContext(String type, String module, String context) {
        return subscriptionCustomizationConfigurationRepository.findCustomizationsByTypeModuleContext(type, module, context);
    }

    public boolean isCustomizationExist(String name) {
        return subscriptionCustomizationConfigurationRepository.isCustomizationExist(name);
    }
}
