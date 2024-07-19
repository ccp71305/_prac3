package com.inttra.mercury.booking.networkservices.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;

@Slf4j
@Singleton
public class SubscriptionServiceCacheImpl implements SubscriptionService {

    private final SubscriptionServiceImpl subscriptionService;
    private final ServiceCache<String, List<Subscription>> companyIdToSubscriptionCache;
    private final ServiceCache<String, List<Subscription>> ediIdToSubscriptionCache;

    @Inject
    public SubscriptionServiceCacheImpl(
            SubscriptionServiceImpl subscriptionService,
            @Named(LocalCacheModule.SUBSCRIPTION_CACHE) ServiceCache<String, List<Subscription>> companyIdToSubscriptionCache,
            @Named(LocalCacheModule.EDIID_SUBSCRIPTION_CACHE) ServiceCache<String, List<Subscription>> ediIdToSubscriptionCache) {

        this.subscriptionService = subscriptionService;
        this.companyIdToSubscriptionCache = companyIdToSubscriptionCache;
        this.ediIdToSubscriptionCache = ediIdToSubscriptionCache;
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

    @Override
    public List<Subscription> getSubscriptionsByEdiId(String ediId) {
        if (StringUtils.isBlank(ediId)) {
            return Collections.emptyList();
        }

        return ediIdToSubscriptionCache.getValue(ediId).orElse(Collections.emptyList());
    }
}
