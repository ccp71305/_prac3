package com.inttra.mercury.visibility.inbound.networkservices.subscription;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.inbound.networkservices.NetworkServicesUserClient;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ValidationException;
import javax.ws.rs.core.GenericType;
import java.util.Collections;
import java.util.List;

/**
 * For migration, results need to be retrieved in real-time.
 * Therefore, caching was not included in this client implementation.
 */
@Slf4j
@Singleton
public class SubscriptionClient {
    private static final GenericType<List<Subscription>> RESPONSE_TYPE = new GenericType<>(){};
    private static final String SUBSCRIPTION_SERVICE_KEY = "subscription";
    private final ServiceDefinition serviceDefinition;
    private final NetworkServicesUserClient client;

    @Inject
    public SubscriptionClient(@Named(SUBSCRIPTION_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                              final NetworkServicesUserClient client) {
        this.serviceDefinition = serviceDefinition;
        this.client = client;
    }

    /**
     * Search for Container Event Subscriptions for the provided INTTRA Company ID
     * If more than one subscription is found, the return first subscription
     * @param inttraCompanyId - INTTRA Company Id
     * @param userAccessToken - Access token for making a Network Services Request
     * @return Subscription - First container event subscription for the provided INTTRA Company ID
     * @throws ValidationException Thrown when invalid inputs are provided
     *
     * @param inttraCompanyId
     * @param userAccessToken
     * @return
     * @throws ValidationException
     */
    public Subscription getFirstActiveSubscription(String inttraCompanyId, String userAccessToken) throws ValidationException {
        if (Strings.isNullOrEmpty(inttraCompanyId)) {
            throw new ValidationException("INTTRA Company Id cannot be empty or null");
        }
        List<Subscription> subscriptions = searchByInttraCompanyId(inttraCompanyId, userAccessToken);

        return subscriptions.stream()
                .filter(Subscription::getActiveFlag)
                .findFirst()
                .orElse(null);
    }
    private List<Subscription> searchByInttraCompanyId(String inttraCompanyId, String userAccessToken) {
        String serviceUri = serviceDefinition.getUri() + "/" + ModuleType.ContainerEvent.name() + "/" + inttraCompanyId;
        return client.get(serviceUri, null, userAccessToken, RESPONSE_TYPE).orElse(Collections.emptyList());
    }

    public Subscription createOrUpdateSubscription(Subscription subscription, String userAccessToken) throws ProcessingException{
        return client.put(serviceDefinition.getUri(), subscription, userAccessToken, new GenericType<Subscription>(){});
    }

}
