package com.inttra.mercury.booking.networkservices.subscription;

import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;

import java.util.List;

public interface SubscriptionService {

    List<Subscription> getSubscriptions(Integer inttraCompanyId);

    List<Subscription> getSubscriptions();

    Subscription findByHashKey(String hashKey);

    List<Subscription> getSubscriptionsByEdiId(String ediId);
}
