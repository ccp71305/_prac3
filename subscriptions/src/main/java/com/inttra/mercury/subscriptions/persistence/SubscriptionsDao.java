package com.inttra.mercury.subscriptions.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionQuery;
import com.inttra.mercury.subscriptions.persistence.mapper.SubscriptionsMapper;

import java.util.List;

public class SubscriptionsDao {
    @Inject
    private SubscriptionsMapper mapper;

    public List<Subscription> find(SubscriptionQuery query) {
        return mapper.querySubscriptions(query);
    }

    public Subscription getSubscriptionById(int subscriptionId) {
        return mapper.getSubscriptionById(subscriptionId);
    }
}
