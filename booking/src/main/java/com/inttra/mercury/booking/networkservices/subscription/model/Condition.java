package com.inttra.mercury.booking.networkservices.subscription.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.networkservices.subscription.ConditionEvaluator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
@DynamoDBDocument
public class Condition {

    @JsonIgnore
    @DynamoDBIgnore
    protected static final String STR_EMPTY = "";

    @JsonIgnore
    @DynamoDBIgnore
    protected static String keyNameFormat = "%s_%s";

    @JsonIgnore
    @DynamoDBIgnore
    protected static final Map<String, String> conditionRuleNameMap = getConditionRuleNameMap();

    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    private TargetType targetType;

    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    private Operator operator;

    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    private ValueType valueType;

    @DynamoDBAttribute
    private List<String> values;


    @JsonIgnore
    @DynamoDBIgnore
    public boolean evaluateCondition(Map<String, String> sourceValueMap) {
        final String ruleName = getRuleName(targetType, valueType);
        String sourceValue = sourceValueMap.getOrDefault(ruleName, STR_EMPTY);
        boolean result = false;
        switch (ruleName) {
            case  ConditionEvaluator.CONDITION_CONTEXT_CODE:
                result = ConditionEvaluator.contextCodeEvaluation(sourceValue, operator, values);

            case  ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_UNLOC:
                result = ConditionEvaluator.placeofCarrierReceiptUnlocEvaluation(sourceValue, operator, values);
                break;

            case ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_COUNTRY_CODE:
                result = ConditionEvaluator.placeOfCarrierReceiptCountryCodeEvaluation(sourceValue, operator, values);
                break;

            case ConditionEvaluator.CONDITION_PORT_OF_LOAD_UNLOC:
                result = ConditionEvaluator.portOfLoadUnlocEvaluation(sourceValue, operator, values);
                break;

            case ConditionEvaluator.CONDITION_PORT_OF_LOAD_COUNTRY_CODE:
                result = ConditionEvaluator.portOfLoadCountryCodeEvaluation(sourceValue, operator, values);
                break;

            case ConditionEvaluator.CONDITION_BOOKING_OFFICE_UNLOC:
                result = ConditionEvaluator.bookingOfficeUnlocEvaluation(sourceValue, operator, values);
                break;

            case ConditionEvaluator.CONDITION_BOOKING_OFFICE_COUNTRY_CODE:
                result = ConditionEvaluator.bookingOfficeCountryCodeEvaluation(sourceValue, operator, values);
                break;

            case ConditionEvaluator.CONDITION_BOOKERS_LOCATION_UNLOC:
                result = ConditionEvaluator.bookerLocationUnlocEvaluation(sourceValue, operator, values);
                break;

            case ConditionEvaluator.CONDITION_BOOKERS_LOCATION_COUNTRY_CODE:
                result = ConditionEvaluator.bookerLocationCountryCodeEvaluation(sourceValue, operator, values);
                break;

            case ConditionEvaluator.CONDITION_BOOKERS_INTTRACOMPANYID:
                result = ConditionEvaluator.inttraCompanyIdEvaluation(sourceValue, operator, values);
                break;

            default:
                result = false;
                break;
        }
        log.info(String.format("Condition %s evaulation ; Source value %s ; TargetType %s ; Operator %s ; ValueType %s ; ConfiguredValues %s ; Result %s",
            ruleName, sourceValue, targetType, operator, valueType, String.join(",", values), result));
        return result;
    }

    @DynamoDBIgnore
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
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKER, ValueType.INTTRA_COMPANY_ID), ConditionEvaluator.CONDITION_BOOKERS_INTTRACOMPANYID);
        return conditionRuleNames;
    }

    @DynamoDBIgnore
    private static String getRuleName(TargetType targetType, ValueType valueType) {
        String keyName = String.format(keyNameFormat, targetType, valueType);
        return conditionRuleNameMap.getOrDefault(keyName, "");
    }

}
