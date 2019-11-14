package com.inttra.mercury.sefeed.outprocessor.service;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.common.messaging.RecoverableException;
import com.inttra.mercury.common.networkservices.NetworkServicesException;
import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.common.vo.EnrichedAttributes;
import com.inttra.mercury.subscription.ConditionEvaluator;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ConditionOperator;
import com.inttra.mercury.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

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

    public List<String> getSubscribedIPFList(ContainerEvent containerEvent) {
        try {
            List<Subscription> listSubscriptions = subscriptionCache.get(-100);

            List<String> ipfs = new ArrayList<>();
            Map<String, Object> valuesMap = new HashMap<>();
            List lst = getAllTransactionPartyId(containerEvent);
            if (lst != null && !lst.isEmpty()) {
                valuesMap.put(ConditionEvaluator.CONDITION_TRANSACTIONPARTY_INTTRACOMPANYID, getAllTransactionPartyId(containerEvent));
            }
            for (Subscription subscription : listSubscriptions) {
                if (ConditionEvaluator.evaluateConditions(subscription.getConditions(),
                        ConditionOperator.AND,
                        valuesMap
                )) {
                    ipfs.addAll(subscription.getEDIActions().stream().filter(Objects::nonNull).map(Action::getRefId).collect(Collectors.toList()));
                }
            }
            return ipfs;
        } catch (ExecutionException | UncheckedExecutionException e) {
            if (e.getCause() instanceof RecoverableException)
                throw new RecoverableException(e.getCause());
            throw new NetworkServicesException(e);
        }
    }

    private List<String> getAllTransactionPartyId(ContainerEvent containerEvent) {
        EnrichedAttributes enrichedAttributes = containerEvent.getEnrichedAttributes();

        if (enrichedAttributes != null && enrichedAttributes.getTransactionPartyList() != null) {
            return enrichedAttributes.getTransactionPartyList();
        }
        return Collections.emptyList();
    }
}
