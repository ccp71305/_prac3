package com.inttra.mercury.subscription;

import com.google.common.base.Strings;
import com.inttra.mercury.subscription.model.Condition;
import com.inttra.mercury.subscription.model.ConditionOperator;
import com.inttra.mercury.subscription.model.Operator;
import com.inttra.mercury.subscription.model.TargetType;
import com.inttra.mercury.subscription.model.ValueType;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
    public static final String CONDITION_TRANSACTIONPARTY_WO4F_INTTRACOMPANYID = "CONDITION_TRANSACTIONPARTY_WO4F_INTTRACOMPANYID";
    public static final String CONDITION_BOOKING_ORIGINATED_CHANNEL = "CONDITION_BOOKING_ORIGINATED_CHANNEL";
    public static final String CONDITION_CARRIER_INTTRACOMPANYID = "CONDITION_CARRIER_INTTRACOMPANYID";
    public static final String CONDITION_REQUESTER_COUNTRY_CODE = "CONDITION_REQUESTER_CC";
    public static final String CONDITION_REQUESTER_UNLOC = "CONDITION_REQUESTER_UNLOC";
    public static final String CONDITION_REQUESTER_INTTRACOMPANYID = "CONDITION_REQUESTER_INTTRACOMPANYID";
    public static final String CONDITION_CUSTOMER_IDPPROVIDER = "CONDITION_CUSTOMER_IDPPROVIDER";
    public static final String CONDITION_EVENT_CODE = "CONDITION_EVENT_CODE";

    private static String keyNameFormat = "%s_%s";

    private static final Map<String, String> conditionRuleNameMap = getConditionRuleNameMap();

    public static boolean evaluateValue(String sourceValue, Operator operator, List<String> configuredValues, boolean ignoreCase) {
        if (Strings.isNullOrEmpty(sourceValue)) {
            return false;
        }

        if (ignoreCase) {
            String sourceValueCaseToLower = sourceValue.toLowerCase();
            List<String> configuredValuesToLower = configuredValues.stream().map(val -> val.toLowerCase()).collect(Collectors.toList());
            return evaluateValue(sourceValueCaseToLower, operator, configuredValuesToLower);
        }

        return evaluateValue(sourceValue, operator, configuredValues);
    }

    public static boolean evaluateValueArray(List<String> sourceValueArray, Operator operator, List<String> configuredValues, boolean ignoreCase) {
        if (sourceValueArray == null && sourceValueArray.size() == 0) {
            return false;
        }

        if (ignoreCase) {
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
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.TRANSACTION_PARTY_WO_4F, ValueType.INTTRA_COMPANY_ID),
                ConditionEvaluator.CONDITION_TRANSACTIONPARTY_WO4F_INTTRACOMPANYID);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKING_ORIGINATED_CHANNEL, ValueType.CHANNEL), ConditionEvaluator.CONDITION_BOOKING_ORIGINATED_CHANNEL);

        conditionRuleNames.put(String.format(keyNameFormat, TargetType.CARRIER, ValueType.INTTRA_COMPANY_ID), ConditionEvaluator.CONDITION_CARRIER_INTTRACOMPANYID);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.REQUESTER, ValueType.COUNTRY_CODE), ConditionEvaluator.CONDITION_REQUESTER_COUNTRY_CODE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.REQUESTER, ValueType.UNLOC), ConditionEvaluator.CONDITION_REQUESTER_UNLOC);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.REQUESTER, ValueType.INTTRA_COMPANY_ID), ConditionEvaluator.CONDITION_REQUESTER_INTTRACOMPANYID);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.IDP_PROVIDER, ValueType.IDP_PROVIDER), ConditionEvaluator.CONDITION_CUSTOMER_IDPPROVIDER);

        conditionRuleNames.put(String.format(keyNameFormat, TargetType.EVENT_CODE, ValueType.EVENT_CODE), ConditionEvaluator.CONDITION_EVENT_CODE);
        return conditionRuleNames;
    }

    public static String getRuleName(Condition condition) {
        String keyName = String.format(keyNameFormat, condition.getTargetType(), condition.getValueType());
        return conditionRuleNameMap.getOrDefault(keyName, "");
    }


    public static boolean evaluateConditions(List<Condition> conditionList, ConditionOperator conditionOperator, Map<String, Object> sourceValueMap) {

        // If no condition exists , then its defaulted to true.
        if (conditionList == null || conditionList.isEmpty()) {
            return true;
        }

        boolean subscriptionStatus = false;

        // check for Contextcode.
        Optional<Condition> contextCodeCondition = conditionList.stream()
                .filter(c -> c.getTargetType().equals(TargetType.CONTEXT_CODE)).findFirst();

        // if Context Code is missing. move to next condition set.
        boolean contextStatus = contextCodeCondition.isPresent() ? evaluateCondition(contextCodeCondition.get(), sourceValueMap) : true;
        log.debug(String.format("CONTEXT_CODE Status --> %s", contextStatus));


        if (contextStatus) {
            List<Condition> conditionsExceptContext = conditionList.stream().filter(c -> !c.getTargetType().equals(TargetType.CONTEXT_CODE))
                    .collect(Collectors.toList());

            if (conditionsExceptContext != null && !conditionsExceptContext.isEmpty()) {
                Stream<Boolean> results = conditionsExceptContext.stream().map(condition -> evaluateCondition(condition, sourceValueMap));
                if (ConditionOperator.AND.equals(conditionOperator)) {
                    subscriptionStatus = results.reduce((statusX, statusY) -> statusX && statusY).orElse(false);
                } else if (ConditionOperator.OR.equals(conditionOperator)) {
                    subscriptionStatus = results.reduce((statusX, statusY) -> statusX || statusY).orElse(false);
                }

                log.debug(String.format("Condition Operator '%s' , Final SubscriptionStatus --> %s ", conditionOperator, subscriptionStatus));
            } else {
                // no conditions left.
                subscriptionStatus = true;
            }

        }

        return contextStatus && subscriptionStatus;

    }

    private static boolean evaluateCondition(Condition condition, Map<String, Object> sourceValue) {
        String ruleName = getRuleName(condition);
        Object valueObj = sourceValue.getOrDefault(ruleName, null);
        boolean result = false;
        if (valueObj != null) {
            if (valueObj instanceof String) {
                String valueStr = String.valueOf(valueObj);
                result = evaluateValue(valueStr, condition.getOperator(), condition.getValues(), true);
            } else if (valueObj instanceof ArrayList) {
                List<String> valueArr = (ArrayList) valueObj;
                result = evaluateValueArray(valueArr, condition.getOperator(), condition.getValues(), true);
            }
        }

        log.debug(String.format("Condition %s evaulation ; Source value %s ; TargetType %s ; Operator %s ; ValueType %s ; ConfiguredValues %s ; Result %s",
                ruleName, sourceValue, condition.getTargetType(), condition.getOperator(), condition.getValueType(), String.join(",", condition.getValues()), result));

        return result;
    }


}
