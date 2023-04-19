package com.inttra.mercury.sefeed.outprocessor.service;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.common.messaging.RecoverableException;
import com.inttra.mercury.common.networkservices.NetworkServicesException;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
public class CacheSubscriptionService {
    private static final int CACHE_EXPIRY_IN_MINUTES = 15;
    private static final int CACHE_MAX_SIZE = 1000;
    private final LoadingCache<Integer, List<Subscription>> subscriptionCache;

    @Inject
    public CacheSubscriptionService(SubscriptionService subscriptionService) {
        this.subscriptionCache = CacheBuilder.newBuilder()
                .expireAfterWrite(CACHE_EXPIRY_IN_MINUTES, TimeUnit.MINUTES)
                .maximumSize(CACHE_MAX_SIZE)
                .build(new CacheLoader<Integer, List<Subscription>>() {
                    public List<Subscription> load(Integer inttraCompanyId) {
                        return subscriptionService.getSubscriptionList(inttraCompanyId);
                    }
                });
    }

    public List<Subscription> getSubscriptions(ContainerEvent containerEvent) {
        try {
            List<Subscription> listSubscriptions = subscriptionCache.get(-100);
            return SubscriptionHelper.filterSubscriptions(containerEvent, listSubscriptions);
        } catch (ExecutionException | UncheckedExecutionException e) {
            if (e.getCause() instanceof RecoverableException)
                throw new RecoverableException(e.getCause());
            throw new NetworkServicesException(e);
        }
    }
}
