package com.inttra.mercury.booking.networkservices.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

@Slf4j
@Singleton
public class SubscriptionServiceCacheImpl implements SubscriptionService {

    private final SubscriptionServiceImpl subscriptionService;
    private final ServiceCache<String, List<Subscription>> companyIdToSubscriptionCache;

    @Inject
    public SubscriptionServiceCacheImpl(
            SubscriptionServiceImpl subscriptionService,
            @Named(LocalCacheModule.SUBSCRIPTION_CACHE) ServiceCache<String, List<Subscription>> companyIdToSubscriptionCache) {

        this.subscriptionService = subscriptionService;
        this.companyIdToSubscriptionCache = companyIdToSubscriptionCache;
    }

    @Override
    public List<Subscription> getSubscriptions(Integer inttraCompanyId) {
        if (inttraCompanyId == null || inttraCompanyId == 0) {
            return Collections.emptyList();
        }

       return companyIdToSubscriptionCache.getValue(inttraCompanyId.toString()).orElse(Collections.emptyList());
    }

    @Override
    public List<Subscription> getSubscriptions() {
        return subscriptionService.getSubscriptions();
    }

    @Override
    public Subscription findByHashKey(String hashKey) {
        return subscriptionService.findByHashKey(hashKey);
    }
}
