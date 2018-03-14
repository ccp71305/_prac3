package com.inttra.mercury.subscriptions.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class SubscriptionsService {

    private SubscriptionsDao subscriptionsDao;

    @Inject
    public SubscriptionsService(SubscriptionsDao subscriptionsDao) {
        this.subscriptionsDao = subscriptionsDao;
    }

    public Subscription createOrUpdate(Subscription subscription) {
        return subscriptionsDao.save(subscription);
    }

    public Optional<Subscription> findSubscriptionById(Integer inttraCompanyId, ModuleType moduleType, ContextCode contextCode) {
        final DynamoHashKey<String> id = Subscription.builder()
            .inttraCompnayId(inttraCompanyId)
            .moduleType(moduleType)
            .contextCode(contextCode)
            .build();
        return subscriptionsDao.findOne(id);
    }

    public List<Subscription> findAllSubscriptions(List<Integer> inttraCompanyIds, ModuleType moduleType, ContextCode contextCode) {
        List<DynamoHashKey<String>> subscriptionIds = inttraCompanyIds
            .stream()
            .map(id -> Subscription.builder()
                .inttraCompnayId(id)
                .moduleType(moduleType)
                .contextCode(contextCode)
                .build()
            )
            .distinct()
            .collect(Collectors.toList());
        return subscriptionsDao.findAll(subscriptionIds);
    }

}
