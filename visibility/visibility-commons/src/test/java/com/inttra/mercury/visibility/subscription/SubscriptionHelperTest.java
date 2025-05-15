package com.inttra.mercury.visibility.subscription;


import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.model.containerEvent.TransactionParty;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ActionType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Condition;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ConditionOperator;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Operator;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.TargetType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ValueType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
public class SubscriptionHelperTest {

    @Mock
    private IntegrationProfileFormatService integrationProfileFormatService;

    @Test
    public void testSubscriptionsWithInClause() {
        List<Condition> conditionList = new ArrayList<>();
        Condition condition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.IN).values(Arrays.asList("EE", "I")).build();
        conditionList.add(condition);
        Subscription subscription = Subscription.builder().actions(Collections.singletonList(Action.builder().refId("1").build())).conditions(conditionList).build();

        Set<Subscription> allSubscriptions = new HashSet<>();
        allSubscriptions.add(subscription);
        ContainerEvent containerEvent = ContainerEvent.builder().enrichedProperties(ContainerEventEnrichedProperties.builder().statusEventCode(StatusEventCode.builder().eventCode("EE").build()).build()).build();

        Set<Subscription> filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());
    }

    @Test
    public void testSubscriptionsWithoutBookerEDIPreference() {
        List<Condition> conditionList = new ArrayList<>();
        Condition condition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.IN).values(Arrays.asList("EE", "I")).build();
        conditionList.add(condition);
        Map<String, String> preferences = new HashMap<>();
        preferences.put("sendOnlyToBooker", "true");
        Subscription subscription = Subscription.builder().actions(List.of(Action.builder().refId("1").actionType(ActionType.EDI).build(), Action.builder().refId("2").actionType(ActionType.EDI).build())).preferences(preferences).conditions(conditionList).build();
        Set<Subscription> allSubscriptions = new HashSet<>();
        allSubscriptions.add(subscription);

        assertFilteredSubscriptionCount(allSubscriptions, null, 1);

        preferences.put("sendOnlyToBooker", "false");
        subscription = Subscription.builder().actions(List.of(Action.builder().refId("1").actionType(ActionType.EDI).build(), Action.builder().refId("2").actionType(ActionType.EDI).build())).preferences(preferences).conditions(conditionList).build();
        allSubscriptions = new HashSet<>();
        allSubscriptions.add(subscription);

        assertFilteredSubscriptionCount(allSubscriptions, "CU2002", 1);

    }


    static Stream<Object[]> provideTestCases() {
        return Stream.of(
                new Object[]{"CU2000", "true", 1},
                new Object[]{"CU1234", "true", 0},
                new Object[]{"CU2001", "true", 1},
                new Object[]{"CU2002", "true", 0}
        );
    }

    @ParameterizedTest
    @MethodSource("provideTestCases")
    void testSubscriptionsWithBookerEDIPreference(String bookerEDIId, String sendOnlyToBooker, int expectedSize) {
        Map<String, String> preferences = new HashMap<>();
        preferences.put("sendOnlyToBooker", sendOnlyToBooker);
        List<Condition> conditionList = createConditionList();
        Set<Subscription> allSubscriptions = createSubscriptionSet(preferences, conditionList);
        assertFilteredSubscriptionCount(allSubscriptions, bookerEDIId, expectedSize);
    }

    private List<Condition> createConditionList() {
        Condition condition = Condition.builder()
                .targetType(TargetType.EVENT_CODE)
                .valueType(ValueType.EVENT_CODE)
                .operator(Operator.IN)
                .values(Arrays.asList("EE", "I"))
                .build();
        return List.of(condition);
    }

    private Set<Subscription> createSubscriptionSet(Map<String, String> preferences, List<Condition> conditions) {

        IntegrationProfileFormat ipf1 = new IntegrationProfileFormat();
        ipf1.setIntegrationProfileId(1);
        ipf1.setFormatId(1);
        ipf1.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.receiverEDIId.name())
                        .value("CU2000")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        IntegrationProfileFormat ipf2 = new IntegrationProfileFormat();
        ipf2.setIntegrationProfileId(2);
        ipf2.setFormatId(2);
        ipf2.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.receiverEDIId.name())
                        .value("CU2001")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        Subscription subscription = Subscription.builder()
                .actions(List.of(
                        Action.builder().refId("1").actionType(ActionType.EDI).build(),
                        Action.builder().refId("2").actionType(ActionType.EDI).build()
                ))
                .preferences(preferences)
                .conditions(conditions)
                .build();

        doReturn(ipf1).when(integrationProfileFormatService).getIntegrationProfileFormat("1");
        doReturn(ipf2).when(integrationProfileFormatService).getIntegrationProfileFormat("2");
        return new HashSet<>(List.of(subscription));
    }

    private void assertFilteredSubscriptionCount(Set<Subscription> allSubscriptions, String bookerEDIId, int expectedSize) {
        MatchedBooking matchedBooking = MatchedBooking.builder()
                .bookingParties(Collections.singleton(
                        TransactionParty.builder().partyName("randomName").partyAlias("randomAlias").partyRole("Booker").build()))
                .bookerEDIId(bookerEDIId)
                .build();

        ContainerEvent containerEvent = ContainerEvent.builder()
                .enrichedProperties(ContainerEventEnrichedProperties.builder()
                        .matchedBookings(Collections.singleton(matchedBooking))
                        .statusEventCode(StatusEventCode.builder().eventCode("EE").build())
                        .build())
                .build();

        Set<Subscription> filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(expectedSize, filteredSubscriptions.size());
    }

    @Test
    public void testMultipleSubscriptionsWithBookerEDIPreference() {
        List<Condition> conditionList = List.of(
                Condition.builder()
                        .targetType(TargetType.EVENT_CODE)
                        .valueType(ValueType.EVENT_CODE)
                        .operator(Operator.IN)
                        .values(Arrays.asList("EE", "I"))
                        .build()
        );

        IntegrationProfileFormat ipf1 = new IntegrationProfileFormat();
        ipf1.setIntegrationProfileId(1);
        ipf1.setFormatId(1);
        ipf1.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.receiverEDIId.name())
                        .value("CU2000")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        IntegrationProfileFormat ipf2 = new IntegrationProfileFormat();
        ipf2.setIntegrationProfileId(2);
        ipf2.setFormatId(2);
        ipf2.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name())
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.receiverEDIId.name())
                        .value("CU2001")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name())
                        .value("1")
                        .build()
        ));
        doReturn(ipf1).when(integrationProfileFormatService).getIntegrationProfileFormat("1");
        doReturn(ipf2).when(integrationProfileFormatService).getIntegrationProfileFormat("2");
        Map<String, String> preferences = Map.of("sendOnlyToBooker", "true");

        Set<Subscription> allSubscriptions = Set.of(
                Subscription.builder()
                        .actions(List.of(Action.builder().refId("1").actionType(ActionType.EDI).build()))
                        .preferences(preferences)
                        .conditions(conditionList)
                        .build(),
                Subscription.builder()
                        .actions(List.of(Action.builder().refId("2").actionType(ActionType.EDI).build()))
                        .preferences(preferences)
                        .conditions(conditionList)
                        .build()
        );

        MatchedBooking firstMatchedBooking = MatchedBooking.builder()
                .bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomName").partyAlias("randomAlias").partyRole("Booker").build()))
                .bookerEDIId("CU2000")
                .build();

        MatchedBooking secondMatchedBooking = MatchedBooking.builder()
                .bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomName").partyAlias("randomAlias").partyRole("Booker").build()))
                .bookerEDIId("CU2001")
                .build();

        ContainerEvent containerEvent = ContainerEvent.builder()
                .enrichedProperties(ContainerEventEnrichedProperties.builder()
                        .matchedBookings(Set.of(secondMatchedBooking, firstMatchedBooking))
                        .statusEventCode(StatusEventCode.builder().eventCode("EE").build())
                        .build())
                .build();

        Set<Subscription> filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(2, filteredSubscriptions.size());


    }



    @Test
    public void testSubscriptionsWithNotInClause() {
        List<Condition> conditionList = new ArrayList<>();
        Condition condition = Condition.builder().targetType(TargetType.EVENT_CODE).valueType(ValueType.EVENT_CODE).operator(Operator.NOT_IN).values(Arrays.asList("OA", "I")).build();
        Condition conditionContext = Condition.builder().targetType(TargetType.CONTEXT_CODE).valueType(ValueType.CONTEXT_CODE).operator(Operator.EQ).values(List.of("publishContainerEvent")).build();
        conditionList.add(condition);
        conditionList.add(conditionContext);
        Subscription subscription = Subscription.builder().actions(Collections.singletonList(Action.builder().refId("2").build())).conditions(conditionList).build();

        Set<Subscription> allSubscriptions = new HashSet<>();
        allSubscriptions.add(subscription);
        ContainerEvent containerEvent = ContainerEvent.builder().enrichedProperties(ContainerEventEnrichedProperties.builder().statusEventCode(StatusEventCode.builder().eventCode("A").build()).build()).build();

        Set<Subscription> filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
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
        Subscription subscription = Subscription.builder().actions(Collections.singletonList(Action.builder().refId("1").build())).conditions(conditionList).build();
        Set<Subscription> allSubscriptions = new HashSet<>();
        // Booker Party having null company id
        allSubscriptions.add(subscription);
            MatchedBooking matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomName").partyAlias("randomAlias").partyRole("Booker").partyINTTRACompanyId(null).build())).build();
        ContainerEvent containerEvent = ContainerEvent.builder().enrichedProperties(ContainerEventEnrichedProperties.builder().statusEventCode(StatusEventCode.builder().eventCode("OA").build()).matchedBookings(Collections.singleton(matchedBooking)).build()).build();
        Set<Subscription> filteredSubscriptions;
        // Booker Party having valid company id
        matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomName").partyAlias("randomAlias").partyRole("Booker").partyINTTRACompanyId("802441").build())).build();
        containerEvent.getEnrichedProperties().setMatchedBookings(Collections.singleton(matchedBooking));
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());



        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        subscription.setConditionOperator(ConditionOperator.OR);
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomSecondName").partyAlias("randomSecondAlias").partyRole("Booker").partyINTTRACompanyId("802442").build())).build();
        subscription.setConditionOperator(ConditionOperator.AND);
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("OA");
        containerEvent.getEnrichedProperties().setMatchedBookings(Collections.singleton(matchedBooking));
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());

        matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomSecondName").partyAlias("randomSecondAlias").partyRole("Booker").partyINTTRACompanyId("802443").build())).build();
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("OA");
        containerEvent.getEnrichedProperties().setMatchedBookings(Collections.singleton(matchedBooking));
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        subscription.setConditionOperator(ConditionOperator.OR);
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());

        subscription.setConditionOperator(ConditionOperator.AND);
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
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
        Subscription subscription = Subscription.builder().actions(Collections.singletonList(Action.builder().refId("1").build())).conditions(conditionList).build();

        Set<Subscription> allSubscriptions = new HashSet<>();
        allSubscriptions.add(subscription);
        MatchedBooking matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomName").partyAlias("randomAlias").partyRole("Booker").partyINTTRACompanyId("802444").build())).build();
        ContainerEvent containerEvent = ContainerEvent.builder().enrichedProperties(ContainerEventEnrichedProperties.builder().statusEventCode(StatusEventCode.builder().eventCode("VS").build()).matchedBookings(Collections.singleton(matchedBooking)).build()).build();
        Set<Subscription> filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        subscription.setConditionOperator(ConditionOperator.OR);
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomSecondName").partyAlias("randomSecondAlias").partyRole("Booker").partyINTTRACompanyId("802442").build())).build();
        subscription.setConditionOperator(ConditionOperator.AND);
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("OA");
        containerEvent.getEnrichedProperties().setMatchedBookings(Collections.singleton(matchedBooking));
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());

        matchedBooking = MatchedBooking.builder().bookingParties(Collections.singleton(TransactionParty.builder().partyName("randomSecondName").partyAlias("randomSecondAlias").partyRole("Booker").partyINTTRACompanyId("802443").build())).build();
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("OA");
        containerEvent.getEnrichedProperties().setMatchedBookings(Collections.singleton(matchedBooking));
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        subscription.setConditionOperator(ConditionOperator.OR);
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(1, filteredSubscriptions.size());

        subscription.setConditionOperator(ConditionOperator.AND);
        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions, integrationProfileFormatService);
        assertEquals(0, filteredSubscriptions.size());
    }

    }