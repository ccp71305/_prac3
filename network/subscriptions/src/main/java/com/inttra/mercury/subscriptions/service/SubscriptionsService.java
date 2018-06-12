package com.inttra.mercury.subscriptions.service;

import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
            .inttraCompanyId(inttraCompanyId)
            .moduleType(moduleType)
            .contextCode(contextCode)
            .build();
        return subscriptionsDao.findOne(id);
    }

    public void deleteSubscriptionById(Integer inttraCompanyId, ModuleType moduleType, ContextCode contextCode)
        throws DBRecordNotFoundException {

        final Subscription subscription = Subscription.builder()
            .inttraCompanyId(inttraCompanyId)
            .moduleType(moduleType)
            .contextCode(contextCode)
            .build();
        subscriptionsDao.deleteById(subscription);
    }

    public List<Subscription> findAllSubscriptions(ModuleType moduleType) {
        return subscriptionsDao.findAll(moduleType);
    }

    public List<Subscription> findAllSubscriptions(List<Integer> inttraCompanyIds, ModuleType moduleType, ContextCode contextCode) {
        List<DynamoHashKey<String>> subscriptionIds = inttraCompanyIds
            .stream()
            .map(id -> Subscription.builder()
                .inttraCompanyId(id)
                .moduleType(moduleType)
                .contextCode(contextCode)
                .build()
            )
            .distinct()
            .collect(Collectors.toList());
        return subscriptionsDao.findAll(subscriptionIds);
    }

}
