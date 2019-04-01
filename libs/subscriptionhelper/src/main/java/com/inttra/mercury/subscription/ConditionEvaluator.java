package com.inttra.mercury.subscription;

import com.google.common.base.Strings;
import com.inttra.mercury.subscription.model.Operator;
import com.inttra.mercury.subscription.model.TargetType;
import com.inttra.mercury.subscription.model.ValueType;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class ConditionEvaluator {

    public static final String CONDITION_CONTEXT_CODE = "CONDITION_CONTEXT_CODE";
    public static final String CONDITION_PLACE_OF_RECEIPT_UNLOC = "CONDITION_POR_UNLOC";
    public static final String CONDITION_PLACE_OF_RECEIPT_COUNTRY_CODE = "CONDITION_POR_CC";
    public static final String CONDITION_PORT_OF_LOAD_UNLOC = "CONDITION_POL_UNLOC";
    public static final String CONDITION_PORT_OF_LOAD_COUNTRY_CODE = "CONDITION_POL_CC";
    public static final String CONDITION_BOOKING_OFFICE_UNLOC = "CONDITION_BO_UNLOC";
    public static final String CONDITION_BOOKING_OFFICE_COUNTRY_CODE = "CONDITION_BO_CC";
    public static final String CONDITION_BOOKERS_LOCATION_COUNTRY_CODE = "CONDITION_BL_CC";
    public static final String CONDITION_BOOKERS_LOCATION_UNLOC = "CONDITION_BL_UNLOC";
    public static final String CONDITION_IS_DGS_BOOKING = "CONDITION_IS_DGS_BOOKING";
    public static final String CONDITION_BOOKING_STATE = "CONDITION_BOOKING_STATE";
    public static final String CONDITION_BOOKING_SOURCE = "CONDITION_BOOKING_SOURCE";
    public static final String CONDITION_BOOKER_INTTRACOMPANYID = "CONDITION_BOOKER_INTTRACOMPANYID";
    public static final String CONDITION_TRANSACTIONPARTY_INTTRACOMPANYID = "CONDITION_TRANSACTIONPARTY_INTTRACOMPANYID";

    private static String keyNameFormat = "%s_%s";

    private static final Map<String, String> conditionRuleNameMap = getConditionRuleNameMap();

    public static boolean evaluateValue(String sourceValue, Operator operator, List<String> configuredValues, boolean ignoreCase) {
        if (Strings.isNullOrEmpty(sourceValue)) {
            return false;
        }

        if(ignoreCase) {
            String sourceValueCaseToLower = sourceValue.toLowerCase();
            List<String> configuredValuesToLower = configuredValues.stream().map(val -> val.toLowerCase()).collect(Collectors.toList());
            return evaluateValue(sourceValueCaseToLower, operator, configuredValuesToLower);
        }

        return evaluateValue(sourceValue, operator, configuredValues);
    }

    public static boolean evaluateValueArray (List<String> sourceValueArray, Operator operator, List<String> configuredValues, boolean ignoreCase) {
        if(sourceValueArray == null && sourceValueArray.size() == 0) {
            return false;
        }

        if(ignoreCase) {
            List<String> sourceValueLowerArr = sourceValueArray.stream().map(val -> val.toLowerCase()).collect(Collectors.toList());
            List<String> configuredValuesToLower = configuredValues.stream().map(val -> val.toLowerCase()).collect(Collectors.toList());
            return sourceValueLowerArr.stream().anyMatch(sValue -> evaluateValue(sValue, operator, configuredValuesToLower));
        }

        return sourceValueArray.stream().anyMatch(sValue -> evaluateValue(sValue, operator, configuredValues));
    }

    private static boolean evaluateValue(String sourceValue, Operator operator, List<String> configuredValues) {
        switch (operator) {
            case EQ:
            case IN:
                return configuredValues.contains(sourceValue);

            case CONTAINS:
                return configuredValues.stream().anyMatch(val -> sourceValue.contains(val));

            case NOT_EQ:
            case NOT_IN:
                return !configuredValues.contains(sourceValue);

            case STARTS_WITH:
                return configuredValues.stream().anyMatch(val -> sourceValue.startsWith(val));

            default:
                return false;
        }
    }



    private static Map<String, String> getConditionRuleNameMap() {
        Map<String, String> conditionRuleNames = new HashMap<>();
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.CONTEXT_CODE, ValueType.CONTEXT_CODE), ConditionEvaluator.CONDITION_CONTEXT_CODE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.PLACE_OF_RECEIPT, ValueType.UNLOC), ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_UNLOC);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.PLACE_OF_RECEIPT, ValueType.COUNTRY_CODE), ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_COUNTRY_CODE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.PORT_OF_LOAD, ValueType.UNLOC), ConditionEvaluator.CONDITION_PORT_OF_LOAD_UNLOC);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.PORT_OF_LOAD, ValueType.COUNTRY_CODE), ConditionEvaluator.CONDITION_PORT_OF_LOAD_COUNTRY_CODE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKING_OFFICE, ValueType.UNLOC), ConditionEvaluator.CONDITION_BOOKING_OFFICE_UNLOC);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKING_OFFICE, ValueType.COUNTRY_CODE), ConditionEvaluator.CONDITION_BOOKING_OFFICE_COUNTRY_CODE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKERS_LOCATION, ValueType.COUNTRY_CODE), ConditionEvaluator.CONDITION_BOOKERS_LOCATION_COUNTRY_CODE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKERS_LOCATION, ValueType.UNLOC), ConditionEvaluator.CONDITION_BOOKERS_LOCATION_UNLOC);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.IS_DGS_BOOKING, ValueType.BOOLEAN), ConditionEvaluator.CONDITION_IS_DGS_BOOKING);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKING_STATE, ValueType.BOOKING_STATE), ConditionEvaluator.CONDITION_BOOKING_STATE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKING_SOURCE, ValueType.BOOKING_SOURCE), ConditionEvaluator.CONDITION_BOOKING_SOURCE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKER, ValueType.INTTRA_COMPANY_ID), ConditionEvaluator.CONDITION_BOOKER_INTTRACOMPANYID);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.TRANSACTION_PARTY, ValueType.INTTRA_COMPANY_ID),
                ConditionEvaluator.CONDITION_TRANSACTIONPARTY_INTTRACOMPANYID);
        return conditionRuleNames;
    }

    public static String getRuleName(TargetType targetType, ValueType valueType) {
        String keyName = String.format(keyNameFormat, targetType, valueType);
        return conditionRuleNameMap.getOrDefault(keyName, "");
    }
}
