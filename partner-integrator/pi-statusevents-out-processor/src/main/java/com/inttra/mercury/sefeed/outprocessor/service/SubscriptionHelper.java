package com.inttra.mercury.sefeed.outprocessor.service;

import com.inttra.mercury.condition.ConditionEvaluator;
import com.inttra.mercury.condition.ConditionOperator;
import com.inttra.mercury.common.Subscription.Subscription;
import com.inttra.mercury.common.Subscription.TargetType;
import com.inttra.mercury.common.Subscription.ValueType;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SubscriptionHelper {

    public static List<Subscription> filterSubscriptions(ContainerEvent containerEvent,
                                                         List<Subscription> listSubscriptions) {
        List<Subscription> subscriptions = new ArrayList<>();
        Map<String, Object> valuesMap = new HashMap<>();
        List<String> transParties = getAllTransactionPartyId(containerEvent);

        String eventCode = null;
        if (containerEvent.getEnrichedProperties() != null)
            eventCode = containerEvent.getEnrichedProperties().getStatusEventCode().getEventCode();

        if (eventCode != null)
            valuesMap.put(String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.EVENT_CODE.name(), ValueType.EVENT_CODE.name()), eventCode);

        if (!transParties.isEmpty()) {
            valuesMap.put(String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.TRANSACTION_PARTY.name(), ValueType.INTTRA_COMPANY_ID.name()), transParties);
        }

        List<String> partiesWO4F = getAllTransactionPartyIdWO4F(containerEvent);
        if (!partiesWO4F.isEmpty()) {
            valuesMap.put(String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.TRANSACTION_PARTY_WO_4F.name(), ValueType.INTTRA_COMPANY_ID.name()), partiesWO4F);
        }

        if (listSubscriptions != null)
            for (Subscription subscription : listSubscriptions) {
                        if (ConditionEvaluator.evaluateConditions(Collections.unmodifiableList(subscription.getConditions()),
                                ConditionOperator.AND,
                                valuesMap
                        )) {
                            subscriptions.add(subscription);
                }
            }
        return subscriptions;
    }

    private static List<String> getAllTransactionPartyId(ContainerEvent containerEvent) {
        ContainerEventEnrichedProperties enrichedAttributes = containerEvent.getEnrichedProperties();
        List<String> transactionParties = new ArrayList<>();
        if (enrichedAttributes != null && enrichedAttributes.getRecipientCompanyIds() != null && enrichedAttributes.getRequestedRecipients() != null) {
            transactionParties.addAll(enrichedAttributes.getRecipientCompanyIds());
            transactionParties.addAll(enrichedAttributes.getRequestedRecipients().stream().map(NetworkParticipant::getInttraCompanyId).collect(Collectors.toSet()));
            return transactionParties;
        }
        return Collections.emptyList();
    }

    private static List<String> getAllTransactionPartyIdWO4F(ContainerEvent containerEvent) {
        ContainerEventEnrichedProperties enrichedAttributes = containerEvent.getEnrichedProperties();
        if (enrichedAttributes != null && enrichedAttributes.getRecipientCompanyIds() != null) {
            return new ArrayList<>(enrichedAttributes.getRecipientCompanyIds());
        }
        return Collections.emptyList();
    }
}
