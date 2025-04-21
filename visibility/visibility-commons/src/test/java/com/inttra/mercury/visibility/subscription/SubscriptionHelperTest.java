package com.inttra.mercury.visibility.subscription;


import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.model.containerEvent.TransactionParty;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Condition;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ConditionOperator;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Operator;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.TargetType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ValueType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SubscriptionHelperTest {

    @Test
    public void testSubscriptionsWithInClause() {
        List<Condition> conditionList = new ArrayList<>();
        Condition condition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.IN).values(Arrays.asList("EE", "I")).build();
        conditionList.add(condition);
        Subscription subscription = Subscription.builder().conditions(conditionList).build();

        Set<Subscription> allSubscriptions = new HashSet<>();
        allSubscriptions.add(subscription);
        ContainerEvent containerEvent = ContainerEvent.builder().enrichedProperties(ContainerEventEnrichedProperties.builder().statusEventCode(StatusEventCode.builder().eventCode("EE").build()).build()).build();

        Set<Subscription> filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());
    }

    @Test
    public void testSubscriptionsWithNotInClause() {
        List<Condition> conditionList = new ArrayList<>();
        Condition condition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.NOT_IN).values(Arrays.asList("OA", "I")).build();
        Condition conditionContext = Condition.builder().targetType(TargetType.CONTEXT_CODE).valueType(ValueType.CONTEXT_CODE).operator(Operator.EQ).values(Arrays.asList("publishContainerEvent")).build();
        conditionList.add(condition);
        conditionList.add(conditionContext);
        Subscription subscription = Subscription.builder().conditions(conditionList).build();

        Set<Subscription> allSubscriptions = new HashSet<>();
        allSubscriptions.add(subscription);
        ContainerEvent containerEvent = ContainerEvent.builder().enrichedProperties(ContainerEventEnrichedProperties.builder().statusEventCode(StatusEventCode.builder().eventCode("A").build()).build()).build();

        Set<Subscription> filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());
    }

    @Test
    public void testSubscriptionForBookerFilterWithInClause()
    {
        List<Condition> conditionList = new ArrayList<>();
        Condition bookerCondition = Condition.builder().targetType(TargetType.BOOKER).valueType(ValueType.INTTRA_COMPANY_ID).operator(Operator.IN).values(Arrays.asList("802441","802442")).build();
        Condition eventCodeCondition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.IN).values(Arrays.asList("OA", "I")).build();
        Condition conditionContext = Condition.builder().targetType(TargetType.CONTEXT_CODE).valueType(ValueType.CONTEXT_CODE).operator(Operator.EQ).values(List.of("publishContainerEvent")).build();
        conditionList.add(bookerCondition);
        conditionList.add(eventCodeCondition);
        conditionList.add(conditionContext);
        Subscription subscription = Subscription.builder().conditions(conditionList).build();

        Set<Subscription> allSubscriptions = new HashSet<>();
        // Booker Party having null company id
        allSubscriptions.add(subscription);
            MatchedBooking matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomName").partyAlias("randomAlias").partyRole("Booker").partyINTTRACompanyId(null).build())).build();
        ContainerEvent containerEvent = ContainerEvent.builder().enrichedProperties(ContainerEventEnrichedProperties.builder().statusEventCode(StatusEventCode.builder().eventCode("OA").build()).matchedBookings(Collections.singleton(matchedBooking)).build()).build();
        Set<Subscription> filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);

        // Booker Party having valid company id
        matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomName").partyAlias("randomAlias").partyRole("Booker").partyINTTRACompanyId("802441").build())).build();
        containerEvent.getEnrichedProperties().setMatchedBookings(Collections.singleton(matchedBooking));
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());



        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        subscription.setConditionOperator(ConditionOperator.OR);
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomSecondName").partyAlias("randomSecondAlias").partyRole("Booker").partyINTTRACompanyId("802442").build())).build();
        subscription.setConditionOperator(ConditionOperator.AND);
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("OA");
        containerEvent.getEnrichedProperties().setMatchedBookings(Collections.singleton(matchedBooking));
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());

        matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomSecondName").partyAlias("randomSecondAlias").partyRole("Booker").partyINTTRACompanyId("802443").build())).build();
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("OA");
        containerEvent.getEnrichedProperties().setMatchedBookings(Collections.singleton(matchedBooking));
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        subscription.setConditionOperator(ConditionOperator.OR);
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());

        subscription.setConditionOperator(ConditionOperator.AND);
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());

    }

    @Test
    public void testSubscriptionForBookerFilterWithNotInClause()
    {
        List<Condition> conditionList = new ArrayList<>();
        Condition BookerCondition = Condition.builder().targetType(TargetType.BOOKER).valueType(ValueType.INTTRA_COMPANY_ID).operator(Operator.NOT_IN).values(Arrays.asList("802441","802442")).build();
        Condition eventCodeCondition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.NOT_IN).values(Arrays.asList("OA", "I")).build();
        Condition conditionContext = Condition.builder().targetType(TargetType.CONTEXT_CODE).valueType(ValueType.CONTEXT_CODE).operator(Operator.EQ).values(List.of("publishContainerEvent")).build();
        conditionList.add(BookerCondition);
        conditionList.add(eventCodeCondition);
        conditionList.add(conditionContext);
        Subscription subscription = Subscription.builder().conditions(conditionList).build();

        Set<Subscription> allSubscriptions = new HashSet<>();
        allSubscriptions.add(subscription);
        MatchedBooking matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomName").partyAlias("randomAlias").partyRole("Booker").partyINTTRACompanyId("802444").build())).build();
        ContainerEvent containerEvent = ContainerEvent.builder().enrichedProperties(ContainerEventEnrichedProperties.builder().statusEventCode(StatusEventCode.builder().eventCode("VS").build()).matchedBookings(Collections.singleton(matchedBooking)).build()).build();
        Set<Subscription> filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        subscription.setConditionOperator(ConditionOperator.OR);
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomSecondName").partyAlias("randomSecondAlias").partyRole("Booker").partyINTTRACompanyId("802442").build())).build();
        subscription.setConditionOperator(ConditionOperator.AND);
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("OA");
        containerEvent.getEnrichedProperties().setMatchedBookings(Collections.singleton(matchedBooking));
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());

        matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomSecondName").partyAlias("randomSecondAlias").partyRole("Booker").partyINTTRACompanyId("802443").build())).build();
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("OA");
        containerEvent.getEnrichedProperties().setMatchedBookings(Collections.singleton(matchedBooking));
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        subscription.setConditionOperator(ConditionOperator.OR);
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(1, filteredSubscriptions.size());

        subscription.setConditionOperator(ConditionOperator.AND);
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        assertEquals(0, filteredSubscriptions.size());
    }
}