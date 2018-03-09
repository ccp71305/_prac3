package com.inttra.mercury.booking.networkservices.subscription;


import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;

import java.util.List;

public interface SubscriptionService {
    String PATH_KEY = "subscriptions";

    List<Subscription> findSubscriptions(String contextCode, Integer... networkParticipantIds);
}
