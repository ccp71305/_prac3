package com.inttra.mercury.booking.preferences;

import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ConditionOperator;
import com.inttra.mercury.booking.carrierrule.model.Operator;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PreferenceEvaluatorTest {

    private PreferenceEvaluator evaluator;

    @BeforeEach
    void setUp() {
        evaluator = PreferenceEvaluator.builder()
                .bookerInttraCompanyId("INTTRA123")
                .bookerCountryCode("US")
                .build();
    }


    @Test
    void testEvaluateConditionsAndAllTrue() {
        Condition c1 = new Condition(TargetType.BOOKER, Operator.EQ,ValueType.INTTRA_COMPANY_ID, List.of("INTTRA123"));
        Condition c2 = new Condition(TargetType.BOOKERS_LOCATION, Operator.EQ, ValueType.COUNTRY_CODE,List.of("US"));
        assertTrue(evaluator.evaluateConditions(List.of(c1, c2), ConditionOperator.AND));
    }

    @Test
    void testEvaluateConditionsOOneTrue() {
        Condition c1 = new Condition(TargetType.BOOKER, Operator.EQ,ValueType.GLOBAL_PARENT_ID, List.of("INTTRA123"));
        Condition c2 = new Condition(TargetType.BOOKERS_LOCATION, Operator.EQ, ValueType.COUNTRY_CODE,List.of("US"));
        assertTrue(evaluator.evaluateConditions(List.of(c1, c2), ConditionOperator.OR));
    }

    @Test
    void testEvaluateConditionsNull() {
        assertTrue(evaluator.evaluateConditions(null, ConditionOperator.AND));
    }

}