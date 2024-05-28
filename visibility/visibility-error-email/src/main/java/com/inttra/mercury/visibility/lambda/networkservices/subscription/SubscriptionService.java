package com.inttra.mercury.visibility.lambda.networkservices.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.lambda.networkservices.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import java.util.Collections;
import java.util.List;

@Slf4j
@Singleton
public class SubscriptionService {
    private static final String SUBSCRIPTION_SERVICE_KEY = "container-event-subscription";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public SubscriptionService(@Named(SUBSCRIPTION_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                               final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    public List<Subscription> getSubscriptions() {
        return client.get(serviceDefinition.getUri(), null, new GenericType<List<Subscription>>(){}).orElse(Collections.emptyList());
    }

}
