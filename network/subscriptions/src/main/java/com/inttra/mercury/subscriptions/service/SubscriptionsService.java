package com.inttra.mercury.subscriptions.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ActionType;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionId;
import com.inttra.mercury.subscriptions.model.TargetType;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;

import java.util.Collections;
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

    public Subscription createOrUpdate(
        Integer inttraCompanyId, ModuleType moduleType, ContextCode contextCode, TargetType targetType, ActionType actionType) {

        final SubscriptionId subscriptionId = new SubscriptionId(inttraCompanyId, moduleType, contextCode);
        final List<Action> actions = subscriptionsDao.findOne(subscriptionId).map(s -> {
            final List<Action> updatedActions = s.getActions();
            boolean found = false;

            for (Action a : updatedActions) {
                if (targetType.equals(a.getTargetType())) {
                    a.setActionType(actionType);
                    found = true;
                }
            }
            if(!found) {
                updatedActions.add(new Action(targetType, actionType));
            }
            return updatedActions;
        }).orElse(
            Collections.singletonList(new Action(targetType, actionType))
        );

        return subscriptionsDao.save(Subscription.builder()
            .subscriptionId(subscriptionId)
            .actions(actions)
            .build());
    }

    public void deleteById(Integer inttraCompanyId, ModuleType moduleType, ContextCode contextCode) {
        final SubscriptionId id = new SubscriptionId(inttraCompanyId, moduleType, contextCode);
        subscriptionsDao.deleteById(id);
    }

    public Optional<Subscription> getFilteredSubscriptionByTargetType(
        Integer inttraCompanyId, ModuleType moduleType, ContextCode contextCode, TargetType targetType) {

        final SubscriptionId id = new SubscriptionId(inttraCompanyId, moduleType, contextCode);
        return subscriptionsDao.findOne(id)
            .map(s -> {
                if (targetType != null) {
                    List<Action> filtered = s.getActions().stream()
                        .filter(a -> targetType.equals(a.getTargetType()))
                        .collect(Collectors.toList());
                    s.setActions(filtered);
                }
                return s;
            });
    }

    public Optional<Subscription> getFilteredSubscriptionByTargetType(Integer inttraCompanyId, ModuleType moduleType, ContextCode contextCode) {
        final SubscriptionId id = new SubscriptionId(inttraCompanyId, moduleType, contextCode);
        return subscriptionsDao.findOne(id);
    }

    public List<Subscription> findAllSubscriptions(List<Integer> inttraCompanyIds, ModuleType moduleType, ContextCode contextCode) {
        List<DynamoHashKey<String>> subscriptionIds = inttraCompanyIds
            .stream()
            .map(id -> new SubscriptionId(id, moduleType, contextCode))
            .collect(Collectors.toList());
        return subscriptionsDao.findAll(subscriptionIds);
    }

}
