package com.inttra.mercury.webbl.networkservices.subscription;


import com.inttra.mercury.networkservices.subscription.model.Condition;
import com.inttra.mercury.networkservices.subscription.model.ConditionOperator;
import com.inttra.mercury.networkservices.subscription.model.Operator;
import com.inttra.mercury.networkservices.subscription.model.Subscription;
import com.inttra.mercury.networkservices.subscription.model.TargetType;
import com.inttra.mercury.networkservices.subscription.model.ValueType;
import com.inttra.mercury.webbl.model.BLVersion;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


public class SubscriptionHelperTest {

    @Test
    public void testFilterSubscriptions() {
        List<Condition> conditions = new ArrayList<>();
        Condition contextcondition = Condition.builder().targetType(TargetType.CONTEXT_CODE).valueType(ValueType.CONTEXT_CODE).operator(Operator.EQ).values(List.of("publishWebBL")).build();
        conditions.add(contextcondition);
        Subscription subscription1 = Subscription.builder().conditionOperator(ConditionOperator.AND).conditions(conditions).build();

        List<Condition> conditions1 = new ArrayList<>();
        Condition contextcondition1 = Condition.builder().targetType(TargetType.CONTEXT_CODE).valueType(ValueType.CONTEXT_CODE).operator(Operator.EQ).values(List.of("submitWebBL")).build();
        conditions1.add(contextcondition1);
        Subscription subscription2 = Subscription.builder().conditionOperator(ConditionOperator.AND).conditions(conditions1).build();

        List<Subscription> subscriptions = List.of(subscription1, subscription2);

        List<Subscription> filteredSubscriptions = SubscriptionHelper.filterSubscriptions(BLVersion.builder().build(), SubscriptionHelper.SUBSCRIPTION_DIRECTION_OUTBOUND, subscriptions);
        assertThat(filteredSubscriptions).isNotNull().hasSize(1).containsExactlyInAnyOrder(subscription1).doesNotContain(subscription2);
    }
}