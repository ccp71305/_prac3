package com.inttra.mercury.visibility.common.networkservices.subscription;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class SubscriptionServiceImpl implements SubscriptionService {

    private final String SUBSCRIPTION_SERVICE_KEY = "subscription";
    private final String MODULE_TYPE = ModuleType.ContainerEvent.name();

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public SubscriptionServiceImpl(@Named(SUBSCRIPTION_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                   final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_BY_COMPANY_ID_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public List<Subscription> getSubscriptions(String inttraCompanyId) {
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + (inttraCompanyId != null ? ("/" + inttraCompanyId) : "");
        Optional<List<Subscription>> subscriptions = client.get(serviceUri, null, new GenericType<List<Subscription>>(){});
        return subscriptions.orElse(Collections.emptyList());
    }

    @Override
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION", maximumSize = 1500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public List<Subscription> getSubscriptions() {
        return getSubscriptions(null);
    }

    @Override
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_BY_HASH", maximumSize = 500, expireAfterWriteInMinutes = 5, enableMetrics = true)
    public Subscription findByHashKey(String hashKey) {
        if (Strings.isNullOrEmpty(hashKey)) {
            log.warn("HashKey must be provided");
            return null;
        }
        String serviceUri = serviceDefinition.getUri() + "/subscription/" + hashKey;
        Optional<Subscription> subscription = client.get(serviceUri, null, Subscription.class);
        return subscription.orElse(null);
    }
}
