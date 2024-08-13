package com.inttra.mercury.visibility.subscription;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.TransactionParty;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ConditionOperator;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.TargetType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ValueType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class SubscriptionHelper {

    public static final String PUBLISH_CONTAINER_EVENT = "publishContainerEvent";
    public static final String PARTY_ROLE_BOOKER = "Booker";

    public static Set<Subscription> filterSubscriptions(ContainerEvent containerEvent, Set<Subscription> allSubscriptions) {
        Map<String, Object> valuesMap = new HashMap<>();
        valuesMap.put(String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.CONTEXT_CODE.name(), ValueType.CONTEXT_CODE.name()), PUBLISH_CONTAINER_EVENT);
        String eventCode = null;
        if (containerEvent.getEnrichedProperties() != null) {
            eventCode = containerEvent.getEnrichedProperties().getStatusEventCode().getEventCode();
        }

        if (eventCode != null) {
            valuesMap.put(String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.EVENT_CODE.name(), ValueType.EVENT_CODE.name()), eventCode);
        }

        List<String> bookerCompanyIds = getBookerCompanyIds(containerEvent);
        if (!bookerCompanyIds.isEmpty()) {
            valuesMap.put(String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.BOOKER.name(), ValueType.INTTRA_COMPANY_ID.name()), bookerCompanyIds);
        }
       /*
        List<String> transParties = getAllTransactionPartyId(containerEvent);
         if (!transParties.isEmpty()) {
            valuesMap.put(ConditionEvaluator.CONDITION_TRANSACTIONPARTY_INTTRACOMPANYID, transParties);
        }

        List<String> partiesWO4F = getAllTransactionPartyIdWO4F(containerEvent);
        if (!partiesWO4F.isEmpty()) {
            valuesMap.put(ConditionEvaluator.CONDITION_TRANSACTIONPARTY_WO4F_INTTRACOMPANYID, partiesWO4F);
        }*/

        return allSubscriptions.stream().filter(subscription ->
                ConditionEvaluator.evaluateConditions(subscription.getConditions(),
                        subscription.getConditionOperator() != null ?
                                subscription.getConditionOperator() : ConditionOperator.AND,
                        valuesMap)).collect(Collectors.toSet());
    }

    private static List<String> getBookerCompanyIds(ContainerEvent containerEvent) {
        List<String> bookerCompanyIds = new ArrayList<>();

        ContainerEventEnrichedProperties enrichedAttributes = containerEvent.getEnrichedProperties();
        if (enrichedAttributes != null && enrichedAttributes.getMatchedBookings() != null) {
            bookerCompanyIds = enrichedAttributes.getMatchedBookings()
                    .stream()
                    .flatMap(item -> item.getBookingParties().stream()
                            .filter(bk -> PARTY_ROLE_BOOKER.equals(bk.getPartyRole())).
                            map(TransactionParty::getPartyINTTRACompanyId)).
                    collect(Collectors.toList());
        }
        return bookerCompanyIds;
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
