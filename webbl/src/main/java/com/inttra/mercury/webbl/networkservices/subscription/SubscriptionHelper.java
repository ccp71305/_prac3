package com.inttra.mercury.webbl.networkservices.subscription;


import com.inttra.mercury.subscription.ConditionEvaluator;
import com.inttra.mercury.subscription.model.ConditionOperator;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.webbl.model.BLVersion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubscriptionHelper {

    public static final String SUBSCRIPTION_DIRECTION_OUTBOUND = "outbound";

    public static List<Subscription> filterSubscriptions(BLVersion version, String direction, List<Subscription> subscriptionsList) {
        List<Subscription> subscriptions = new ArrayList<>();
        Map<String, Object> valuesMap = new HashMap<>();
        valuesMap.put(ConditionEvaluator.CONDITION_CONTEXT_CODE, SUBSCRIPTION_DIRECTION_OUTBOUND.equalsIgnoreCase(direction) ? "publishWebBL" : "");

        if (subscriptionsList != null) {
            for (Subscription subscription : subscriptionsList) {
                if (ConditionEvaluator.evaluateConditions(subscription.getConditions(), ConditionOperator.AND, valuesMap)) {
                    subscriptions.add(subscription);
                }
            }
        }
        return subscriptions;
    }
}
