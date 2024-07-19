package com.inttra.mercury.webbl.networkservices.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.networkservices.subscription.model.Subscription;
import com.inttra.mercury.webbl.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.webbl.networkservices.NetworkServiceClient;
import com.inttra.mercury.webbl.networkservices.NetworkServicesException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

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
    private final String SUBSCRIPTION_SERVICE_KEY = "subscription";
    private final String MODULE_TYPE = "webBL";

    @Inject
    public SubscriptionService(@Named(SUBSCRIPTION_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                               final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    private List<Subscription> getSubscriptions(String inttraCompanyId) {
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + (inttraCompanyId != null ? ("/" + inttraCompanyId) : "");
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        Optional<List<Subscription>> subscriptions = client.get(serviceUri, params, new GenericType<List<Subscription>>() {
        });
        return subscriptions.orElse(Collections.emptyList());
    }

    public List<Subscription> getFTPIdSubscriptions(String ftpId) {
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + "/ftpid/" + ((ftpId != null) ? ftpId : "");
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        Optional<List<Subscription>> subscriptions = client.get(serviceUri, params, new GenericType<List<Subscription>>() {
        });
        return subscriptions.orElse(Collections.emptyList());
    }

    private Optional<Subscription> getSubscriptionByHashKey(String hashKey) {
        String serviceUri = serviceDefinition.getUri() + "/subscription/" + hashKey;
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        return client.get(serviceUri, params, new GenericType<Subscription>() {
        });
    }

    public List<Subscription> getSubscriptionList(String inttraCompanyId) {
        return getSubscriptions(inttraCompanyId);
    }

    public Set<Subscription> getSubscriptionsByHashKeys(List<String> hashKeys) {
        Set<Subscription> subscriptions = null;
        if (!hashKeys.isEmpty()) {
            try {
                subscriptions = hashKeys.stream().map(this::getSubscriptionByHashKey).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toSet());
            } catch (Exception e) {
                if (e.getCause() instanceof RecoverableException)
                    throw new RecoverableException(e.getMessage(), e);
                throw new NetworkServicesException(e);
            }
        }
        return subscriptions;
    }
}
