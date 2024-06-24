package com.inttra.mercury.sefeed.outprocessor.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.common.messaging.RecoverableException;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.networkservices.NetworkServicesException;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.common.Subscription.Subscription;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class SubscriptionService {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "subscription";

    private final String MODULE_TYPE = "container-event";

    @Inject
    public SubscriptionService(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                               final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    private List<Subscription> getSubscriptions(Integer inttraCompanyId) {
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + (inttraCompanyId != null ? ("/" + inttraCompanyId.toString()) : "");
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();

        Optional<List<Subscription>> subscriptions = client.get(serviceUri, params, new GenericType<List<Subscription>>() {
        });
        return subscriptions.orElse(Collections.emptyList());
    }

    private Optional<Subscription> getSubscriptionByHashKey(String hashKey) {
        String serviceUri = serviceDefinition.getUri() + "/subscription/" + hashKey;
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        return client.get(serviceUri, params, new GenericType<Subscription>() {});
    }

    public List<Subscription> getSubscriptionList(Integer inttraCompanyId) {
        return getSubscriptions(inttraCompanyId);
    }

    public Set<Subscription> getSubscriptionsByHashKeys(List<String> hashKeys) {
        Set<Subscription> subscriptions = null;
        if (!hashKeys.isEmpty()) {
            try {
                subscriptions = hashKeys.stream().map(this::getSubscriptionByHashKey).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toSet());
            } catch (Exception e) {
                if (e.getCause() instanceof RecoverableException)
                    throw new RecoverableException(e.getCause());
                throw new NetworkServicesException(e);
            }
        }
        return subscriptions;
    }
}
