package com.inttra.mercury.booking.rapidreservation.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.base.Strings;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@Builder
public class Condition {

    @JsonIgnore

    protected static final String STR_EMPTY = "";

    @JsonIgnore

    protected static String keyNameFormat = "%s_%s";

    @JsonIgnore

    private static final Map<String, RuleType> conditionRuleType = getConditionRules();

    private TargetType targetType;

    private Operator operator;

    private ValueType valueType;

    private Set<String> values;

    @JsonIgnore

    public boolean evaluateCondition(Map<RuleType, String> sourceValueMap) {
        RuleType ruleType = getRuleType();
        String sourceValue = sourceValueMap.getOrDefault(ruleType, STR_EMPTY);
        boolean result;
        switch (ruleType) {
            case  PLACE_OF_RECEIPT_UNLOC:
                result = placeofCarrierReceiptUnlocEvaluation(sourceValue, operator, values);
                break;

            case PLACE_OF_RECEIPT_COUNTRY_CODE:
                result = placeOfCarrierReceiptCountryCodeEvaluation(sourceValue, operator, values);
                break;

            case BOOKERS_INTTRACOMPANYID:
                result = inttraCompanyIdEvaluation(sourceValue, operator, values);
                break;

            case BOOKERS_LOCATION_UNLOC:
                result = bookersLocationReceiptUnlocEvaluation(sourceValue, operator, values);
                break;

            case BOOKERS_LOCATION_COUNTRY_CODE:
                result = bookersLocationReceiptCountryCodeEvaluation(sourceValue, operator, values);
                break;

            default:
                result = false;
                break;
        }
        log.info(String.format("Condition %s evaluation ; Source value %s ; TargetType %s ; Operator %s ; ValueType %s ; ConfiguredValues %s ; Result %s",
            ruleType.toString(), sourceValue, targetType, operator, valueType, String.join(",", values), result));
        return result;
    }


    private static Map<String, RuleType> getConditionRules() {
        Map<String, RuleType> conditionRuleNames = new HashMap<>();
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.PLACE_OF_RECEIPT, ValueType.UNLOC), RuleType.PLACE_OF_RECEIPT_UNLOC);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.PLACE_OF_RECEIPT, ValueType.COUNTRY_CODE), RuleType.PLACE_OF_RECEIPT_COUNTRY_CODE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKER, ValueType.INTTRA_COMPANY_ID), RuleType.BOOKERS_INTTRACOMPANYID);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKERS_LOCATION, ValueType.UNLOC), RuleType.BOOKERS_LOCATION_UNLOC);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKERS_LOCATION, ValueType.COUNTRY_CODE), RuleType.BOOKERS_LOCATION_COUNTRY_CODE);

        return conditionRuleNames;
    }


    private RuleType getRuleType() {
        String keyName = String.format(keyNameFormat, this.targetType, this.valueType);
        return conditionRuleType.getOrDefault(keyName, null);
    }


    private boolean inttraCompanyIdEvaluation(String inttraCompanyId, Operator operator, Set<String> configuredValues) {
        return evaluateValue(inttraCompanyId, operator, configuredValues);
    }


    private boolean placeofCarrierReceiptUnlocEvaluation(String unloc , Operator operator, Set<String> configuredValues) {
        return evaluateValue(unloc, operator, configuredValues);
    }


    private boolean placeOfCarrierReceiptCountryCodeEvaluation(String countryCode, Operator operator, Set<String> configuredValues) {
        return evaluateValue(countryCode, operator, configuredValues);
    }


    private boolean bookersLocationReceiptUnlocEvaluation(String unloc , Operator operator, Set<String> configuredValues) {
        return evaluateValue(unloc, operator, configuredValues);
    }


    private boolean bookersLocationReceiptCountryCodeEvaluation(String countryCode, Operator operator, Set<String> configuredValues) {
        return evaluateValue(countryCode, operator, configuredValues);
    }


    private boolean evaluateValue(String sourceValue, Operator operator, Set<String> configuredValues) {
        if (Strings.isNullOrEmpty(sourceValue)) {
            return false;
        }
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
}
