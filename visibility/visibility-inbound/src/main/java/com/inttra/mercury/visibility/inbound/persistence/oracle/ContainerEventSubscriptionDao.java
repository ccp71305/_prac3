package com.inttra.mercury.visibility.inbound.persistence.oracle;

import com.inttra.mercury.visibility.inbound.model.core.CoreContainerEventSubscription;
import com.inttra.mercury.visibility.inbound.model.core.NetworkServicesPreferenceToCoreServiceAttribute;
import com.inttra.mercury.visibility.inbound.persistence.oracle.mapper.ContainerEventSubscriptionMapper;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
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
        List<CoreContainerEventSubscription> subscriptions = mapper.getSubscriptionsByInttraCompanyId(inttraCompanyId);
        return (subscriptions == null)
                ? Collections.emptyList()
                : subscriptions.parallelStream()
                .filter(subscription -> subscription.getSubscriptionTransporterStatus() != null &&
                        subscription.getSubscriptionTransporterStatus() == 1)
                .collect(Collectors.toList());
    }

    public List<CoreContainerEventSubscription> getInactiveSubscriptionsByInttraCompanyId(Integer inttraCompanyId) {
        List<CoreContainerEventSubscription> subscriptions = mapper.getSubscriptionsByInttraCompanyId(inttraCompanyId);
        return (subscriptions == null)
                ? Collections.emptyList()
                : subscriptions.parallelStream()
                .filter(subscription -> subscription.getSubscriptionTransporterStatus() == null ||
                        subscription.getSubscriptionTransporterStatus() == 0)
                .collect(Collectors.toList());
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
