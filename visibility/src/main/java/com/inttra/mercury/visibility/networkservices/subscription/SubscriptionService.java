package com.inttra.mercury.visibility.networkservices.subscription;

import com.inttra.mercury.subscription.model.Subscription;

import java.util.List;

public interface SubscriptionService {
    List<Subscription> getSubscriptions(String inttraCompanyId);
    List<Subscription> getSubscriptions();
    Subscription findByHashKey(String hashKey);
}
