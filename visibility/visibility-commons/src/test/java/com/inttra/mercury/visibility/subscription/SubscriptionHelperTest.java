package com.inttra.mercury.visibility.subscription;


import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Condition;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Operator;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.TargetType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ValueType;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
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
        Assert.assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        Assert.assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        Assert.assertEquals(0, filteredSubscriptions.size());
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
        Assert.assertEquals(1, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("I");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        Assert.assertEquals(0, filteredSubscriptions.size());

        containerEvent.getEnrichedProperties().getStatusEventCode().setEventCode("VD");
        filteredSubscriptions = SubscriptionHelper.filterSubscriptions(containerEvent, allSubscriptions);
        Assert.assertEquals(1, filteredSubscriptions.size());
    }
}