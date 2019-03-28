package com.inttra.mercury.subscription.model;

import com.inttra.mercury.subscription.ConditionEvaluator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@Builder
public class Condition {
    protected static final String STR_EMPTY = "";
    private TargetType targetType;

    private Operator operator;

    private ValueType valueType;

    private List<String> values;


    public boolean evaluateCondition(Map<String, String> sourceValueMap) {
        final String ruleName = ConditionEvaluator.getRuleName(targetType, valueType);
        String sourceValue = sourceValueMap.getOrDefault(ruleName, STR_EMPTY);
        boolean result = false;
        switch (ruleName) {

            case  ConditionEvaluator.CONDITION_CONTEXT_CODE:
            case  ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_UNLOC:
            case ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_COUNTRY_CODE:
            case ConditionEvaluator.CONDITION_PORT_OF_LOAD_UNLOC:
            case ConditionEvaluator.CONDITION_PORT_OF_LOAD_COUNTRY_CODE:
            case ConditionEvaluator.CONDITION_BOOKING_OFFICE_UNLOC:
            case ConditionEvaluator.CONDITION_BOOKING_OFFICE_COUNTRY_CODE:
            case ConditionEvaluator.CONDITION_BOOKERS_LOCATION_UNLOC:
            case ConditionEvaluator.CONDITION_BOOKERS_LOCATION_COUNTRY_CODE:
            case ConditionEvaluator.CONDITION_BOOKING_STATE:
            case ConditionEvaluator.CONDITION_BOOKING_SOURCE:
            case ConditionEvaluator.CONDITION_BOOKER_INTTRACOMPANYID:
            case ConditionEvaluator.CONDITION_TRANSACTIONPARTY_INTTRACOMPANYID:
                result = ConditionEvaluator.evaluateValue(sourceValue, operator, values, false);
                break;

            case ConditionEvaluator.CONDITION_IS_DGS_BOOKING:
                result = ConditionEvaluator.evaluateValue(sourceValue, operator, values, true);
                break;

            default:
                result = false;
                break;
        }

        log.info(String.format("Condition %s evaulation ; Source value %s ; TargetType %s ; Operator %s ; ValueType %s ; ConfiguredValues %s ; Result %s",
            ruleName, sourceValue, targetType, operator, valueType, String.join(",", values), result));
        return result;
    }

}
