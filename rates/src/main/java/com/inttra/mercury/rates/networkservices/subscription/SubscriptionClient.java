package com.inttra.mercury.rates.networkservices.subscription;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.common.ServiceCache;
import com.inttra.mercury.rates.networkservices.NetworkClient;
import com.inttra.mercury.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import java.util.List;

/**
 * handles retrieving subscription (customer rates data) from network services
 */
@Singleton
@Slf4j
public class SubscriptionClient {
    private static final String SUBSCRIPTION_SERVICE_KEY = "subscription";
    private static final String SUBSCRIPTION_CACHE_KEY = "subscription";
    private static final GenericType<List<Subscription>> SUBSCRIPTION_LIST_TYPE = new GenericType<List<Subscription>>() {};

    private final ServiceDefinition subscriptionServiceDefinition;
    private final NetworkClient networkClient;
    private final ServiceCache<String, List<Subscription>> cachedSubscriptions;

    @Inject
    public SubscriptionClient(@Named(SUBSCRIPTION_SERVICE_KEY) final ServiceDefinition subscriptionServiceDefinition,
                              final NetworkClient networkClient) {
        this.subscriptionServiceDefinition = subscriptionServiceDefinition;
        this.networkClient = networkClient;
        this.cachedSubscriptions = new ServiceCache<>(createCacheLoaderForSubscriptions());
    }

    /**
     * Find Subscription for the given inttraCompanyId and active status
     * @param inttraCompanyId Integer value representing the INTTRA Company Id
     * @param isActive Subscription activity status TRUE = active, FALSE = inactive
     * @return Subscription
     */
    public Subscription getSubscriptionByInttraCompanyId(Integer inttraCompanyId, boolean isActive) {
        List<Subscription> subscriptions = cachedSubscriptions.getValue(SUBSCRIPTION_CACHE_KEY);
        return subscriptions.stream()
                .filter(subscription -> (inttraCompanyId.intValue() == subscription.getInttraCompanyId().intValue()))
                .filter(subscription -> (isActive == subscription.getActiveFlag()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Cache NetworkParticipant by INTTRA Company Id
     */
    private CacheLoader<String, List<Subscription>> createCacheLoaderForSubscriptions() {
        return new CacheLoader<String, List<Subscription>>() {
            @Override
            public List<Subscription> load(final String key) throws Exception {
                final List<Subscription> subscriptionList = networkClient.get(
                        subscriptionServiceDefinition.getUri(), null, SUBSCRIPTION_LIST_TYPE);
                if (subscriptionList == null || subscriptionList.isEmpty() ) {
                    return null;
                }
                return subscriptionList;
            }
        };
    }

}
