package com.inttra.mercury.oceanschedules.process.common.networkservices.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import java.util.List;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class SubscriptionServiceImpl {

    private final NetworkServiceClient client;
    private final String NETWORK_SERVICE_KEY = "subscription";
    private final String MODULE_TYPE = "oceanschedules";
    private final String serviceUri;
    private static final String BACK_SLASH = "/";

    @Inject
    public SubscriptionServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
            final NetworkServiceClient client) {
        this.client = client;
        serviceUri = serviceDefinition.getUri() + BACK_SLASH + MODULE_TYPE;
    }

    @ExternalCall
    public List<Subscription> getIndividualSubscription(String inttraCompanyId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        return client.get(serviceUri + BACK_SLASH + inttraCompanyId, params, new GenericType<List<Subscription>>() {
        });
    }

    @ExternalCall
    public List<Subscription> getAllSubscriptions() {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        return client.get(serviceUri, params, new GenericType<List<Subscription>>() {
        });
    }
}
