package com.inttra.mercury.webbl.networkservices.subscription;


import com.inttra.mercury.condition.ConditionEvaluator;
import com.inttra.mercury.condition.ConditionOperator;
import com.inttra.mercury.networkservices.subscription.model.Subscription;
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
        valuesMap.put(String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, ConditionEvaluator.TARGET_TYPE_CONTEXT_CODE_NAME, ConditionEvaluator.TARGET_TYPE_CONTEXT_CODE_NAME), SUBSCRIPTION_DIRECTION_OUTBOUND.equalsIgnoreCase(direction) ? "publishWebBL" : "");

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
