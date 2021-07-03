package com.inttra.mercury.visibility.common.networkservices.subscription;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;

import java.util.List;

@ImplementedBy(SubscriptionServiceImpl.class)
public interface SubscriptionService {
    List<Subscription> getSubscriptionsByCompanyId(String inttraCompanyId);
    List<Subscription> getSubscriptions();
    Subscription findByHashKey(String hashKey);
    List<Subscription> getSubscriptionsByEdiId(String ediId);
}
