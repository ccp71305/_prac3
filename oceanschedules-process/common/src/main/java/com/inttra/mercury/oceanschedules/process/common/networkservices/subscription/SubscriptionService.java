package com.inttra.mercury.oceanschedules.process.common.networkservices.subscription;


import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;

import java.util.List;

public interface SubscriptionService {
    String PATH_KEY = "subscriptionSearchPath";

    List<Subscription> findSubscriptions(String contextCode, Integer... networkParticipantIds);
}
