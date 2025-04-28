package com.inttra.mercury.visibility.subscription;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.model.containerEvent.TransactionParty;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ConditionOperator;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.TargetType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ValueType;

import java.util.ArrayList;
import java.util.Objects;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class SubscriptionHelper {

    private static IntegrationProfileFormatService integrationProfileFormatService;
    public static final String PUBLISH_CONTAINER_EVENT = "publishContainerEvent";
    public static final String PARTY_ROLE_BOOKER = "Booker";
    public static final String SEND_ONLY_TO_BOOKER = "sendOnlyToBooker";

    public SubscriptionHelper(IntegrationProfileFormatService integrationProfileFormatService) {
        SubscriptionHelper.integrationProfileFormatService = integrationProfileFormatService;
    }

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

        Set<Subscription> filtered = allSubscriptions.stream().filter(subscription ->
                ConditionEvaluator.evaluateConditions(subscription.getConditions(),
                        subscription.getConditionOperator() != null ?
                                subscription.getConditionOperator() : ConditionOperator.AND,
                        valuesMap)).collect(Collectors.toSet());

        return filtered.stream().map(subscription -> {
            if (subscription.getPreferences() != null && "true".equals(subscription.getPreferences().get(SEND_ONLY_TO_BOOKER)) ) {
                Set<String> bookerEdiIds = containerEvent.getEnrichedProperties().getMatchedBookings().stream()
                        .map(MatchedBooking::getBookerEDIId)
                        .filter(Objects::nonNull).collect(Collectors.toSet());
                if (!bookerEdiIds.isEmpty()) {
                    List<Action> actions = subscription.getErrorEmailActions();
                    List<Action> filteredEDIActions = subscription.getEDIActions().stream().filter(ediAction -> {
                        IntegrationProfileFormat integrationProfileFormat = integrationProfileFormatService.getIntegrationProfileFormat(ediAction.getRefId());
                        return bookerEdiIds.contains(integrationProfileFormat.getReceiverEdiId());
                    }).toList();
                    actions.addAll(filteredEDIActions);
                    subscription.setActions(actions);
                }
            }
            return subscription;
        }).filter(subscription -> null != subscription.getActions() && !subscription.getActions().isEmpty()).collect(Collectors.toSet());
    }

    private static List<String> getBookerCompanyIds(ContainerEvent containerEvent) {
        List<String> bookerCompanyIds = new ArrayList<>();

        ContainerEventEnrichedProperties enrichedAttributes = containerEvent.getEnrichedProperties();
        if (enrichedAttributes != null && enrichedAttributes.getMatchedBookings() != null) {
            bookerCompanyIds = enrichedAttributes.getMatchedBookings()
                    .stream()
                    .flatMap(item -> item.getBookingParties().stream()
                            .filter(bk -> PARTY_ROLE_BOOKER.equals(bk.getPartyRole()) && bk.getPartyINTTRACompanyId() != null)
                            .map(TransactionParty::getPartyINTTRACompanyId))
                            .collect(Collectors.toList());
        }
        return bookerCompanyIds;
    }
}
