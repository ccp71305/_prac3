package com.inttra.mercury.booking.networkservices.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class SubscriptionServiceImpl implements SubscriptionService {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "subscription";

    private final String MODULE_TYPE = "booking";

    @Inject
    public SubscriptionServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                   final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @ExternalCall
    public List<Subscription> getSubscriptions(Integer inttraCompanyId) {
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + (inttraCompanyId != null ? ("/" + inttraCompanyId.toString()) : "");
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();

        Optional<List<Subscription>> subscriptions = client.get(serviceUri,params,new GenericType<List<Subscription>>(){});
        return subscriptions.orElse(Collections.emptyList());
    }
    
    @ExternalCall
    public List<Subscription> getSubscriptions() {
    	return getSubscriptions(null);
    }
    
    @ExternalCall
    public Subscription findByHashKey(String hashKey) {
    	String serviceUri = serviceDefinition.getUri() + "/subscription/" + hashKey;
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        Optional<Subscription> subscription = client.get(serviceUri, params, Subscription.class);
        return subscription.orElse(null);
    }

    @ExternalCall
    public List<Subscription> getSubscriptionsByEdiId(String ediId) {
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + "/ediid/" + ediId;
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();

        Optional<List<Subscription>> subscriptions = client.get(serviceUri, params, new GenericType<List<Subscription>>() {
        });
        return subscriptions.orElse(Collections.emptyList());
    }
}
