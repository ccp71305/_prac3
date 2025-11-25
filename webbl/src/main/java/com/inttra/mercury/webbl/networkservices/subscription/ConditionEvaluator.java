package com.inttra.mercury.webbl.networkservices.subscription;

import com.google.common.base.Strings;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.inttra.mercury.networkservices.subscription.model.Condition;
import com.inttra.mercury.networkservices.subscription.model.ConditionOperator;
import com.inttra.mercury.networkservices.subscription.model.Operator;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConditionEvaluator {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(ConditionEvaluator.class);
    public static final String SOURCE_VALUES_KEY_FORMAT = "%s_%s";
    public static final String TARGET_TYPE_CONTEXT_CODE_NAME = "CONTEXT_CODE";

    public static boolean evaluateConditions(List<Condition> conditionList, ConditionOperator conditionOperator, Map<String, Object> sourceValueMap) {
        return evaluateConditions(conditionList, conditionOperator, sourceValueMap, false);
    }

    public static boolean evaluateConditions(List<Condition> conditionList, ConditionOperator conditionOperator, Map<String, Object> sourceValueMap, boolean mandateContextCode) {
        if (conditionList == null || conditionList.isEmpty()) {
            return !mandateContextCode;
        }

        boolean default_ContextStatus = !mandateContextCode;

        // Partition conditions into context and non-context in a single pass
        Condition contextCodeCondition = null;
        List<Condition> conditionsExceptContext = new ArrayList<>();

        for (Condition condition : conditionList) {
            if (condition.getTargetType() != null && TARGET_TYPE_CONTEXT_CODE_NAME.equalsIgnoreCase(condition.getTargetType().name())) {
                contextCodeCondition = condition;
            } else {
                conditionsExceptContext.add(condition);
            }
        }

        // Evaluate context code condition
        boolean contextStatus = contextCodeCondition != null
            ? evaluateCondition(contextCodeCondition, sourceValueMap)
            : default_ContextStatus;

        log.debug("CONTEXT_CODE Status --> {}", contextStatus);

        if (!contextStatus) {
            return false; // Early exit if context check fails
        }

        if (conditionsExceptContext.isEmpty()) {
            return true;
        }

        // Use short-circuit evaluation for better performance
        boolean subscriptionStatus = false;
        if (ConditionOperator.AND.equals(conditionOperator)) {
            subscriptionStatus = conditionsExceptContext.stream()
                .allMatch(condition -> evaluateCondition(condition, sourceValueMap));
        } else if (ConditionOperator.OR.equals(conditionOperator)) {
            subscriptionStatus = conditionsExceptContext.stream()
                .anyMatch(condition -> evaluateCondition(condition, sourceValueMap));
        }

        log.debug("Condition Operator '{}' , Final SubscriptionStatus --> {} ", conditionOperator, subscriptionStatus);
        return subscriptionStatus;
    }

    private static boolean evaluateCondition(Condition condition, Map<String, Object> sourceValue) {
        // Null safety checks
        if (condition == null || condition.getTargetType() == null || condition.getValueType() == null
            || condition.getOperator() == null || condition.getValues() == null || condition.getValues().isEmpty()) {
            log.warn("Invalid condition: null or missing required fields");
            return false;
        }

        String keyName = String.format("%s_%s", condition.getTargetType().name(), condition.getValueType().name());
        Object valueObj = sourceValue.getOrDefault(keyName, null);
        boolean result = false;

        if (valueObj != null) {
            if (valueObj instanceof String valueStr) {
                // Pattern matching for instanceof (Java 16+)
                result = evaluateValue(valueStr, condition.getOperator(), condition.getValues());
            } else if (valueObj instanceof List<?>) {
                try {
                    @SuppressWarnings("unchecked")
                    List<String> valueArr = (List<String>) valueObj;
                    result = evaluateValueArray(valueArr, condition.getOperator(), condition.getValues());
                } catch (ClassCastException e) {
                    log.error("Invalid list type for key {}: {}", keyName, e.getMessage());
                }
            }
        }

        log.debug("Condition evaluation ; Source value {} ; TargetType {} ; Operator {} ; ValueType {} ; ConfiguredValues {} ; Result {}",
            sourceValue, condition.getTargetType(), condition.getOperator(), condition.getValueType(),
            String.join(",", condition.getValues()), result);
        return result;
    }

    private static boolean evaluateValueArray(List<String> sourceValueArray, Operator operator, List<String> configuredValues) {
        if (sourceValueArray == null || sourceValueArray.isEmpty()) {
            return false;
        }

        // Convert configured values to lowercase once
        List<String> configuredValuesToLower = configuredValues.stream()
            .map(String::toLowerCase)
            .toList();

        // Check if any source value matches, converting each to lowercase inline
        return sourceValueArray.stream()
            .filter(java.util.Objects::nonNull)
            .map(String::toLowerCase)
            .anyMatch(sValue -> evaluateValue(sValue, operator, configuredValuesToLower));
    }

    private static boolean evaluateValue(String sourceValue, Operator operator, List<String> configuredValues) {
        if (Strings.isNullOrEmpty(sourceValue)) {
            return false;
        }

        // Note: sourceValue should already be lowercase when called from evaluateValueArray
        // For direct calls, convert to lowercase
        String sourceValueLowerCase = sourceValue.toLowerCase();

        // Convert configured values to lowercase (optimization: should already be lowercase from caller)
        List<String> configuredValuesLower = configuredValues.stream()
            .map(String::toLowerCase)
            .toList();

        return switch (operator) {
            case EQ, IN -> configuredValuesLower.contains(sourceValueLowerCase);
            case CONTAINS -> configuredValuesLower.stream().anyMatch(sourceValueLowerCase::contains);
            case NOT_EQ, NOT_IN -> !configuredValuesLower.contains(sourceValueLowerCase);
            case STARTS_WITH -> configuredValuesLower.stream().anyMatch(sourceValueLowerCase::startsWith);
        };
    }
}