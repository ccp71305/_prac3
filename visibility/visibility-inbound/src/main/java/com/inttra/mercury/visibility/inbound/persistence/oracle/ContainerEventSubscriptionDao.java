package com.inttra.mercury.visibility.inbound.persistence.oracle;

import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.inbound.model.core.CoreContainerEventSubscription;
import com.inttra.mercury.visibility.inbound.model.core.NetworkServicesPreferenceToCoreServiceAttribute;
import com.inttra.mercury.visibility.inbound.persistence.oracle.mapper.ContainerEventSubscriptionMapper;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
public class ContainerEventSubscriptionDao {
    private final ContainerEventSubscriptionMapper mapper;

    @Inject
    public ContainerEventSubscriptionDao(ContainerEventSubscriptionMapper mapper) {
        this.mapper = mapper;
    }

    public List<CoreContainerEventSubscription> getActiveSubscriptionsByInttraCompanyId(Integer inttraCompanyId) {
        List<CoreContainerEventSubscription> subscriptions = mapper.getSubscriptions(inttraCompanyId, null, 1);
        return (subscriptions == null)
                ? Collections.emptyList()
                : subscriptions;
    }

    public CoreContainerEventSubscription getSubscriptionsBySubscriptionTransportId(Integer subscriptionTransporterId) throws ProcessingException {
        List<CoreContainerEventSubscription> subscriptions = mapper.getSubscriptions(null, subscriptionTransporterId, null);
        if (subscriptions == null || subscriptions.isEmpty()) {
            return null;
        } else if (subscriptions.size() > 1) {
            throw new ProcessingException("Found more than one Core T&T subscription for Subscription Transporter Id: " + subscriptionTransporterId);
        }
        return subscriptions.get(0);
    }

    public List<String> getSubscriptionPreferences(Integer serviceSubscriptionId, NetworkServicesPreferenceToCoreServiceAttribute serviceAttributeDefinition) {
        return (NetworkServicesPreferenceToCoreServiceAttribute.excludedCarrierList == serviceAttributeDefinition)
                ? mapper.getSubscriptionPreferencesForExcludedCarriers(serviceSubscriptionId)
                : mapper.getSubscriptionPreferences(serviceSubscriptionId, serviceAttributeDefinition.getCoreServiceAttributeDefinitionId());
    }

    public Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>> getAllSubscriptionPreferences(Integer serviceSubscriptionId) {
        return Arrays.stream(NetworkServicesPreferenceToCoreServiceAttribute.values())
                .collect(Collectors.toMap(Function.identity(), attribute -> getSubscriptionPreferences(serviceSubscriptionId, attribute)));
    }

    public boolean disableSubscription(Integer subscriptionTransporterId) {
        return mapper.updateSubscriptionStatus(subscriptionTransporterId, 0) == 1;
    }

    public boolean enableSubscription(Integer subscriptionTransporterId) {
        return mapper.updateSubscriptionStatus(subscriptionTransporterId, 1) == 1;
    }
}
