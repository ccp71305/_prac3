package com.inttra.mercury.webbl.networkservices.subscription;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.networkservices.subscription.model.Subscription;
import com.inttra.mercury.webbl.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.webbl.networkservices.NetworkServicesException;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
public class CacheSubscriptionService {
    public static final String INTTRA_COMPANY_ID = "INTTRACompanyId";
    public static final String FTP = "FTP";
    private static final int CACHE_EXPIRY_IN_MINUTES = 60;
    private static final int CACHE_MAX_SIZE = 1000;
    private final LoadingCache<SubscriptionCacheKey, List<Subscription>> subscriptionCache;

    @Inject
    public CacheSubscriptionService(SubscriptionService subscriptionService) {
        this.subscriptionCache = CacheBuilder.newBuilder()
                .expireAfterWrite(CACHE_EXPIRY_IN_MINUTES, TimeUnit.MINUTES)
                .maximumSize(CACHE_MAX_SIZE).build(new CacheLoader<SubscriptionCacheKey, List<Subscription>>() {
                    public List<Subscription> load(SubscriptionCacheKey cacheKey) {
                        if (INTTRA_COMPANY_ID.equals(cacheKey.getType())) {
                            return subscriptionService.getSubscriptionList(cacheKey.getValue());
                        } else if (FTP.equals(cacheKey.getType())) {
                            return subscriptionService.getFTPIdSubscriptions(cacheKey.getValue());
                        } else {
                            return subscriptionService.getSubscriptionList(cacheKey.getValue());
                        }
                    }
                });
    }

    public List<Subscription> getSubscriptions(String companyId) {
        try {
            return subscriptionCache.get(SubscriptionCacheKey.builder().value(companyId).type(INTTRA_COMPANY_ID).build());
        } catch (ExecutionException | UncheckedExecutionException e) {
            if (e.getCause() instanceof RecoverableException) throw new RecoverableException(e.getMessage(), e);
            throw new NetworkServicesException(e);
        }
    }

    public List<Subscription> getFTPIdSubscriptions(String ftpId) {
        try {
            return subscriptionCache.get(SubscriptionCacheKey.builder().value(ftpId).type(FTP).build());
        } catch (ExecutionException | UncheckedExecutionException e) {
            if (e.getCause() instanceof RecoverableException) throw new RecoverableException(e.getMessage(), e);
            throw new NetworkServicesException(e);
        }
    }
}
