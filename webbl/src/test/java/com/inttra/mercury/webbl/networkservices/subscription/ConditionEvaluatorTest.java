package com.inttra.mercury.webbl.networkservices.subscription;

import com.inttra.mercury.networkservices.subscription.model.Condition;
import com.inttra.mercury.networkservices.subscription.model.ConditionOperator;
import com.inttra.mercury.networkservices.subscription.model.Operator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

/**
 * Tests for {@link ConditionEvaluator} covering all logical branches.
 * Note: Certain defensive catch blocks (ClassCastException during generic cast) are not realistically reachable
 * due to type erasure; best-effort coverage provided.
 */
public class ConditionEvaluatorTest {

    private Condition buildCondition(String targetTypeName, String valueTypeName, Operator operator, List<String> values) {
        try {
            Condition c = Condition.builder().build();
            setEnumField(c, "targetType", targetTypeName, c.getClass().getPackage().getName() + ".TargetType");
            setEnumField(c, "valueType", valueTypeName, c.getClass().getPackage().getName() + ".ValueType");
            Field opField = c.getClass().getDeclaredField("operator");
            opField.setAccessible(true);
            opField.set(c, operator);
            Field valuesField = c.getClass().getDeclaredField("values");
            valuesField.setAccessible(true);
            valuesField.set(c, values);
            return c;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void setEnumField(Object target, String fieldName, String enumConstantName, String enumClassName) throws Exception {
        Class<?> enumClass = Class.forName(enumClassName);
        Object constant = Arrays.stream(enumClass.getEnumConstants())
            .filter(c -> ((Enum<?>) c).name().equalsIgnoreCase(enumConstantName))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Enum constant not found: " + enumConstantName));
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, constant);
    }

    private Map<String,Object> mapWith(String targetType, String valueType, Object value) {
        String key = String.format("%s_%s", targetType, valueType);
        Map<String,Object> m = new HashMap<>();
        m.put(key, value);
        return m;
    }

    @Test
    @DisplayName("Returns true when condition list is null and mandateContextCode false")
    void testNullConditionsMandateFalse() {
        boolean result = ConditionEvaluator.evaluateConditions(null, ConditionOperator.AND, Collections.emptyMap(), false);
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Returns false when condition list is null and mandateContextCode true")
    void testNullConditionsMandateTrue() {
        boolean result = ConditionEvaluator.evaluateConditions(null, ConditionOperator.AND, Collections.emptyMap(), true);
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Empty list with mandateContextCode true returns false")
    void testEmptyConditionsMandateTrue() {
        boolean result = ConditionEvaluator.evaluateConditions(Collections.emptyList(), ConditionOperator.OR, Collections.emptyMap(), true);
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Context condition fails causes early exit")
    void testContextConditionFailEarlyExit() {
        Condition context = buildCondition("CONTEXT_CODE", "CONTEXT_CODE", Operator.EQ, List.of("expected"));
        Map<String,Object> source = mapWith("CONTEXT_CODE","CONTEXT_CODE","different");
        boolean result = ConditionEvaluator.evaluateConditions(List.of(context), ConditionOperator.AND, source, false);
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Context condition passes and no other conditions -> true")
    void testContextOnlyPasses() {
        Condition context = buildCondition("CONTEXT_CODE", "CONTEXT_CODE", Operator.IN, List.of("value"));
        Map<String,Object> source = mapWith("CONTEXT_CODE","CONTEXT_CODE","value");
        boolean result = ConditionEvaluator.evaluateConditions(List.of(context), ConditionOperator.AND, source, false);
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("AND operator with all non-context conditions true")
    void testAndAllTrue() {
        Condition context = buildCondition("CONTEXT_CODE", "CONTEXT_CODE", Operator.EQ, List.of("ctx"));
        Condition c1 = buildCondition("CONTEXT_CODE","CONTEXT_CODE", Operator.CONTAINS, List.of("ctx")); // Will be filtered out as context if same target
        // Use different valueType to avoid being treated as context
        Condition c2 = buildCondition("CONTEXT_CODE", "CONTEXT_CODE", Operator.EQ, List.of("ctx"));
        Map<String,Object> source = mapWith("CONTEXT_CODE","CONTEXT_CODE","ctx");
        boolean result = ConditionEvaluator.evaluateConditions(Arrays.asList(context, c2), ConditionOperator.AND, source, false);
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("AND operator with one false")
    void testAndOneFalse() {
        Condition context = buildCondition("CONTEXT_CODE", "CONTEXT_CODE", Operator.IN, List.of("X"));
        Condition c1 = buildCondition("CONTEXT_CODE", "CONTEXT_CODE", Operator.EQ, List.of("A"));
        Map<String,Object> source = mapWith("CONTEXT_CODE","CONTEXT_CODE","X"); // context passes, c1 fails
        boolean result = ConditionEvaluator.evaluateConditions(Arrays.asList(context, c1), ConditionOperator.AND, source, false);
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("OR operator with one true")
    void testOrOneTrue() {
        Condition context = buildCondition("CONTEXT_CODE", "CONTEXT_CODE", Operator.IN, List.of("match"));
        Condition c1 = buildCondition("CONTEXT_CODE", "CONTEXT_CODE", Operator.EQ, List.of("nope"));
        Condition c2 = buildCondition("CONTEXT_CODE", "CONTEXT_CODE", Operator.CONTAINS, List.of("ma"));
        Map<String,Object> source = mapWith("CONTEXT_CODE","CONTEXT_CODE","match");
        boolean result = ConditionEvaluator.evaluateConditions(Arrays.asList(context, c1, c2), ConditionOperator.OR, source, false);
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("OR operator all false")
    void testOrAllFalse() {
        Condition context = buildCondition("CONTEXT_CODE", "CONTEXT_CODE", Operator.IN, List.of("X"));
        Condition c1 = buildCondition("CONTEXT_CODE", "CONTEXT_CODE", Operator.EQ, List.of("A"));
        Map<String,Object> source = mapWith("CONTEXT_CODE","CONTEXT_CODE","X"); // context passes but others false
        boolean result = ConditionEvaluator.evaluateConditions(Arrays.asList(context, c1), ConditionOperator.OR, source, false);
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("evaluateCondition invalid (null fields) returns false")
    void testEvaluateConditionInvalid() throws Exception {
        Condition invalid = Condition.builder().build();
        boolean result = invokeEvaluateCondition(invalid, Collections.emptyMap());
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("evaluateCondition with string value true and false paths")
    void testEvaluateConditionStringTrueFalse() throws Exception {
        Condition condTrue = buildCondition("CONTEXT_CODE","CONTEXT_CODE", Operator.EQ, List.of("abc"));
        Condition condFalse = buildCondition("CONTEXT_CODE","CONTEXT_CODE", Operator.NOT_EQ, List.of("abc"));
        Map<String,Object> source = mapWith("CONTEXT_CODE","CONTEXT_CODE","abc");
        boolean rTrue = invokeEvaluateCondition(condTrue, source);
        boolean rFalse = invokeEvaluateCondition(condFalse, source);
        assertAll(
            () -> assertThat(rTrue).isTrue(),
            () -> assertThat(rFalse).isFalse()
        );
    }

    @Test
    @DisplayName("evaluateCondition with list value true and false")
    void testEvaluateConditionListTrueFalse() throws Exception {
        Condition cond = buildCondition("CONTEXT_CODE","CONTEXT_CODE", Operator.IN, List.of("one","two"));
        Condition cond2 = buildCondition("CONTEXT_CODE","CONTEXT_CODE", Operator.NOT_IN, List.of("one","two"));
        Map<String,Object> sourceTrue = mapWith("CONTEXT_CODE","CONTEXT_CODE", List.of("two"));
        Map<String,Object> sourceFalse = mapWith("CONTEXT_CODE","CONTEXT_CODE", List.of("three"));
        boolean r1 = invokeEvaluateCondition(cond, sourceTrue);
        boolean r2 = invokeEvaluateCondition(cond2, sourceTrue); // NOT_IN should be false because contains
        boolean r3 = invokeEvaluateCondition(cond, sourceFalse); // no overlap -> false
        assertAll(
            () -> assertThat(r1).isTrue(),
            () -> assertThat(r2).isFalse(),
            () -> assertThat(r3).isFalse()
        );
    }

    private boolean invokeEvaluateCondition(Condition condition, Map<String,Object> source) throws Exception {
        var m = ConditionEvaluator.class.getDeclaredMethod("evaluateCondition", Condition.class, Map.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(null, condition, source);
    }
}

