package com.inttra.mercury.sefeed.outprocessor.service;

import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.common.vo.EnrichedAttributes;
import com.inttra.mercury.subscription.ConditionEvaluator;
import com.inttra.mercury.subscription.model.ConditionOperator;
import com.inttra.mercury.subscription.model.Subscription;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubscriptionHelper {

    public List<Subscription> filterSubscriptions(ContainerEvent containerEvent, List<Subscription> listSubscriptions) {
        List<Subscription> subscriptions = new ArrayList<>();
        Map<String, Object> valuesMap = new HashMap<>();
        List<String> transParties = getAllTransactionPartyId(containerEvent);

        String eventCode = null;
        if (containerEvent.getEnrichedAttributes() != null)
            eventCode = containerEvent.getEnrichedAttributes().getEventCode();

        if (eventCode != null)
            valuesMap.put(ConditionEvaluator.CONDITION_EVENT_CODE, eventCode);

        if (transParties != null && !transParties.isEmpty()) {
            valuesMap.put(ConditionEvaluator.CONDITION_TRANSACTIONPARTY_INTTRACOMPANYID, transParties);
        }

        List<String> partiesWO4F = getAllTransactionPartyIdWO4F(containerEvent);
        if (partiesWO4F != null && !partiesWO4F.isEmpty()) {
            valuesMap.put(ConditionEvaluator.CONDITION_TRANSACTIONPARTY_WO4F_INTTRACOMPANYID, partiesWO4F);
        }

        if (listSubscriptions != null)
            for (Subscription subscription : listSubscriptions) {
                        if (ConditionEvaluator.evaluateConditions(subscription.getConditions(),
                                ConditionOperator.AND,
                                valuesMap
                        )) {
                            subscriptions.add(subscription);
                }
            }
        return subscriptions;
    }

    private List<String> getAllTransactionPartyId(ContainerEvent containerEvent) {
        EnrichedAttributes enrichedAttributes = containerEvent.getEnrichedAttributes();

        if (enrichedAttributes != null && enrichedAttributes.getTransactionPartyList() != null) {
            return enrichedAttributes.getTransactionPartyList();
        }
        return Collections.emptyList();
    }

    private List<String> getAllTransactionPartyIdWO4F(ContainerEvent containerEvent) {
        EnrichedAttributes enrichedAttributes = containerEvent.getEnrichedAttributes();

        if (enrichedAttributes != null && enrichedAttributes.getTransactionPartyWithout4FList() != null) {
            return enrichedAttributes.getTransactionPartyWithout4FList();
        }
        return Collections.emptyList();
    }
}
