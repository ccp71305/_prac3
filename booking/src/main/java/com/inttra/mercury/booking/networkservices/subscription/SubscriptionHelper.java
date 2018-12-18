package com.inttra.mercury.booking.networkservices.subscription;

import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.Condition;
import com.inttra.mercury.booking.networkservices.subscription.model.Operator;
import com.inttra.mercury.booking.networkservices.subscription.model.TargetType;
import com.inttra.mercury.booking.networkservices.subscription.model.ValueType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;

public class SubscriptionHelper {

    private static String keyNameFormat = "%s_%s";

    private static final Map<String, String> conditionRuleNameMap = getConditionRuleNameMap();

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
        return conditionRuleNames;
    }

    public static String getRuleName(TargetType targetType, ValueType valueType) {
        String keyName = String.format(keyNameFormat, targetType, valueType);
        return conditionRuleNameMap.getOrDefault(keyName, "");
    }
}
