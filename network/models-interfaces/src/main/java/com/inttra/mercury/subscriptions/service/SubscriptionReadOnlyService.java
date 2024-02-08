package com.inttra.mercury.subscriptions.service;

import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;

import java.util.List;

public interface SubscriptionReadOnlyService {

    List<Subscription> findSubscription(Integer inttraCompanyId, ModuleType moduleType, boolean includeInActive);
}
