package com.inttra.mercury.subscriptions.persistence.mapper;

import com.google.inject.Inject;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.SubscriptionQuery;

import java.util.List;

public class SubscriptionsDao {
    @Inject
    private SubscriptionsMapper mapper;

    public List<Action> findSubscription(SubscriptionQuery query) {
        return mapper.querySubscriptions(query);
    }
}
