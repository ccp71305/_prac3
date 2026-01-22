package com.inttra.mercury.subscriptions.Utils;

import com.inttra.mercury.subscriptions.model.Condition;
import com.inttra.mercury.subscriptions.model.ConditionOperator;
import com.inttra.mercury.subscriptions.model.Operator;
import com.inttra.mercury.subscriptions.model.TargetType;
import com.inttra.mercury.subscriptions.model.ValueType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit test for ConditionEvaluator to achieve full Sonar coverage.
 * Tests all public and private methods with various parameter combinations including edge cases.
 */
public class ConditionEvaluatorTest {

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(ConditionEvaluator.class));
    }

    // ===== evaluateConditions Tests =====

    @Test
    void evaluateConditions_withContextCodeAndAndOperator_allConditionsTrue_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("TEST_CONTEXT")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "TEST_CONTEXT");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "DRY");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withContextCodeAndAndOperator_oneConditionFalse_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("TEST_CONTEXT")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "TEST_CONTEXT");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "REEFER");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    @Test
    void evaluateConditions_withContextCodeAndOrOperator_oneConditionTrue_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("TEST_CONTEXT")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY")),
                createCondition(TargetType.BOOKING_STATE, Operator.EQ, ValueType.BOOKING_STATE, Arrays.asList("CONFIRMED"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "TEST_CONTEXT");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "DRY");
        sourceValueMap.put("BOOKING_STATE_BOOKING_STATE", "PENDING");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.OR, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withContextCodeAndOrOperator_allConditionsFalse_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("TEST_CONTEXT")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY")),
                createCondition(TargetType.BOOKING_STATE, Operator.EQ, ValueType.BOOKING_STATE, Arrays.asList("CONFIRMED"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "TEST_CONTEXT");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "REEFER");
        sourceValueMap.put("BOOKING_STATE_BOOKING_STATE", "PENDING");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.OR, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    @Test
    void evaluateConditions_withoutContextCode_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "DRY");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    @Test
    void evaluateConditions_withContextCodeButContextFalse_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("TEST_CONTEXT")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "DIFFERENT_CONTEXT");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "DRY");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    @Test
    void evaluateConditions_withOnlyContextCode_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("TEST_CONTEXT"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "TEST_CONTEXT");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withEmptyConditionsExceptContext_returnsTrue() {
        // Arrange - This tests the branch where conditionsExceptContext is empty after filtering
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("TEST_CONTEXT"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "TEST_CONTEXT");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    // ===== evaluateCondition Tests (via evaluateConditions) =====

    @Test
    void evaluateConditions_withStringValue_evaluatesCorrectly() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "DRY");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withArrayListValue_evaluatesCorrectly() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.PORT_OF_LOAD, Operator.IN, ValueType.UNLOC, Arrays.asList("USNYC"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        ArrayList<String> ports = new ArrayList<>(Arrays.asList("USNYC", "USLAX"));
        sourceValueMap.put("PORT_OF_LOAD_UNLOC", ports);

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withNullSourceValue_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        // CARGO_TYPE_CARGO_TYPE is missing (null)

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    // ===== evaluateValueArray Tests =====

    @Test
    void evaluateConditions_withArrayListContainingMatch_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.PORT_OF_LOAD, Operator.CONTAINS, ValueType.UNLOC, Arrays.asList("NYC"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        ArrayList<String> ports = new ArrayList<>(Arrays.asList("USNYC", "USLAX"));
        sourceValueMap.put("PORT_OF_LOAD_UNLOC", ports);

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withEmptyArrayList_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.PORT_OF_LOAD, Operator.IN, ValueType.UNLOC, Arrays.asList("USNYC"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        ArrayList<String> ports = new ArrayList<>();
        sourceValueMap.put("PORT_OF_LOAD_UNLOC", ports);

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    @Test
    void evaluateConditions_withArrayCaseInsensitive_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.PORT_OF_LOAD, Operator.IN, ValueType.UNLOC, Arrays.asList("usnyc"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        ArrayList<String> ports = new ArrayList<>(Arrays.asList("USNYC", "USLAX"));
        sourceValueMap.put("PORT_OF_LOAD_UNLOC", ports);

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    // ===== evaluateValue Tests - EQ Operator =====

    @Test
    void evaluateConditions_withEqOperator_matchingValue_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "dry");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    // ===== evaluateValue Tests - IN Operator =====

    @Test
    void evaluateConditions_withInOperator_valueInList_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, Operator.IN, ValueType.CARGO_TYPE, Arrays.asList("DRY", "REEFER", "TANK"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "REEFER");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withInOperator_valueNotInList_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, Operator.IN, ValueType.CARGO_TYPE, Arrays.asList("DRY", "REEFER"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "TANK");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    // ===== evaluateValue Tests - CONTAINS Operator =====

    @Test
    void evaluateConditions_withContainsOperator_valueContains_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.BOOKING_STATE, Operator.CONTAINS, ValueType.BOOKING_STATE, Arrays.asList("CONF"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("BOOKING_STATE_BOOKING_STATE", "CONFIRMED");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withContainsOperator_valueDoesNotContain_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.BOOKING_STATE, Operator.CONTAINS, ValueType.BOOKING_STATE, Arrays.asList("PENDING"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("BOOKING_STATE_BOOKING_STATE", "CONFIRMED");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    // ===== evaluateValue Tests - NOT_EQ Operator =====

    @Test
    void evaluateConditions_withNotEqOperator_differentValue_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, Operator.NOT_EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "REEFER");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withNotEqOperator_sameValue_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, Operator.NOT_EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "DRY");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    // ===== evaluateValue Tests - NOT_IN Operator =====

    @Test
    void evaluateConditions_withNotInOperator_valueNotInList_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, Operator.NOT_IN, ValueType.CARGO_TYPE, Arrays.asList("DRY", "REEFER"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "TANK");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withNotInOperator_valueInList_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, Operator.NOT_IN, ValueType.CARGO_TYPE, Arrays.asList("DRY", "REEFER"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "REEFER");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    // ===== evaluateValue Tests - STARTS_WITH Operator =====

    @Test
    void evaluateConditions_withStartsWithOperator_valueStartsWith_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.PORT_OF_LOAD, Operator.STARTS_WITH, ValueType.UNLOC, Arrays.asList("US"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("PORT_OF_LOAD_UNLOC", "USNYC");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withStartsWithOperator_valueDoesNotStartWith_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.PORT_OF_LOAD, Operator.STARTS_WITH, ValueType.UNLOC, Arrays.asList("GB"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("PORT_OF_LOAD_UNLOC", "USNYC");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    // ===== Edge Cases =====

    @Test
    void evaluateConditions_withEmptyString_returnsFalse() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertFalse(result);
    }

    @Test
    void evaluateConditions_caseInsensitivity_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("ctx")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("dry"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "DRY");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withMultipleMatchesInContains_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.BOOKING_STATE, Operator.CONTAINS, ValueType.BOOKING_STATE, Arrays.asList("CONF", "PEND"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("BOOKING_STATE_BOOKING_STATE", "CONFIRMED");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withMultipleMatchesInStartsWith_returnsTrue() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.PORT_OF_LOAD, Operator.STARTS_WITH, ValueType.UNLOC, Arrays.asList("US", "GB"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("PORT_OF_LOAD_UNLOC", "USNYC");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @ParameterizedTest
    @EnumSource(value = ConditionOperator.class)
    void evaluateConditions_withDifferentOperators_doesNotThrow(ConditionOperator operator) {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "DRY");

        // Act & Assert
        assertDoesNotThrow(() -> ConditionEvaluator.evaluateConditions(conditions, operator, sourceValueMap));
    }

    @ParameterizedTest
    @EnumSource(value = Operator.class)
    void evaluateConditions_withAllOperatorTypes_doesNotThrow(Operator operator) {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("CTX")),
                createCondition(TargetType.CARGO_TYPE, operator, ValueType.CARGO_TYPE, Arrays.asList("DRY"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "CTX");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "DRY");

        // Act & Assert
        assertDoesNotThrow(() -> ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap));
    }

    @Test
    void evaluateConditions_verifySourceValuesKeyFormat() {
        // Verify the key format constant
        String expectedFormat = "%s_%s";
        assertEquals(expectedFormat, ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT);
    }

    @Test
    void evaluateConditions_withComplexScenario_multipleConditionsAndOperator_evaluatesCorrectly() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("BOOKING_CONTEXT")),
                createCondition(TargetType.CARGO_TYPE, Operator.IN, ValueType.CARGO_TYPE, Arrays.asList("DRY", "REEFER")),
                createCondition(TargetType.BOOKING_STATE, Operator.NOT_EQ, ValueType.BOOKING_STATE, Arrays.asList("CANCELLED")),
                createCondition(TargetType.PORT_OF_LOAD, Operator.STARTS_WITH, ValueType.UNLOC, Arrays.asList("US"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "BOOKING_CONTEXT");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "DRY");
        sourceValueMap.put("BOOKING_STATE_BOOKING_STATE", "CONFIRMED");
        sourceValueMap.put("PORT_OF_LOAD_UNLOC", "USNYC");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.AND, sourceValueMap);

        // Assert
        assertTrue(result);
    }

    @Test
    void evaluateConditions_withComplexScenario_multipleConditionsOrOperator_evaluatesCorrectly() {
        // Arrange
        List<Condition> conditions = Arrays.asList(
                createCondition(TargetType.CONTEXT_CODE, Operator.EQ, ValueType.CONTEXT_CODE, Arrays.asList("BOOKING_CONTEXT")),
                createCondition(TargetType.CARGO_TYPE, Operator.EQ, ValueType.CARGO_TYPE, Arrays.asList("TANK")),
                createCondition(TargetType.BOOKING_STATE, Operator.EQ, ValueType.BOOKING_STATE, Arrays.asList("CONFIRMED")),
                createCondition(TargetType.PORT_OF_LOAD, Operator.STARTS_WITH, ValueType.UNLOC, Arrays.asList("GB"))
        );
        Map<String, Object> sourceValueMap = new HashMap<>();
        sourceValueMap.put("CONTEXT_CODE_CONTEXT_CODE", "BOOKING_CONTEXT");
        sourceValueMap.put("CARGO_TYPE_CARGO_TYPE", "DRY");
        sourceValueMap.put("BOOKING_STATE_BOOKING_STATE", "CONFIRMED");
        sourceValueMap.put("PORT_OF_LOAD_UNLOC", "USNYC");

        // Act
        boolean result = ConditionEvaluator.evaluateConditions(conditions, ConditionOperator.OR, sourceValueMap);

        // Assert
        assertTrue(result); // At least one condition (BOOKING_STATE) is true
    }

    // ===== Helper Methods =====

    private Condition createCondition(TargetType targetType, Operator operator, ValueType valueType, List<String> values) {
        return Condition.builder()
                .targetType(targetType)
                .operator(operator)
                .valueType(valueType)
                .values(values)
                .build();
    }
}
