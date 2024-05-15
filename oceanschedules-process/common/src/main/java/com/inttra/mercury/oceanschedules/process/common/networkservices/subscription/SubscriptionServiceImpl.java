package com.inttra.mercury.oceanschedules.process.common.networkservices.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Set;

@Slf4j
@Singleton
public class SubscriptionServiceImpl {

    private final NetworkServiceClient client;
    private final String NETWORK_SERVICE_KEY = "subscription";
    private final String MODULE_TYPE = "OceanSchedule";
    private final String serviceUri;
    private static final String BACK_SLASH = "/";

    @Inject
    public SubscriptionServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
            final NetworkServiceClient client) {
        this.client = client;
        serviceUri = serviceDefinition.getUri() + BACK_SLASH + MODULE_TYPE;
    }

    public Set<Subscription> getIndividualSubscription(String inttraCompanyId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        return client.get(serviceUri + BACK_SLASH + inttraCompanyId, params, new GenericType<Set<Subscription>>() {
        });
    }

    public Set<Subscription> getAllSubscriptions() {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        return client.get(serviceUri, params, new GenericType<Set<Subscription>>() {
        });
    }
}
