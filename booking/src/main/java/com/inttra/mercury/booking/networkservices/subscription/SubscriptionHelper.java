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

    public static String getFormatFromActionType(ActionType actionType) {
        switch (actionType) {
            case EDI:
                return "IntegrationProfileFormat";
            case EMAIL:
                return ""; // Todo: to be changed.
            default:
                throw new IllegalArgumentException("Invalid ActionType");
        }
    }

    private static Map<String, String> getConditionRuleNameMap() {
        Map<String, String> conditionRuleNames = new HashMap<>();
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.PLACE_OF_RECEIPT, ValueType.UNLOC), ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_UNLOC);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.PLACE_OF_RECEIPT, ValueType.COUNTRY_CODE), ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_COUNTRY_CODE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.PORT_OF_LOAD, ValueType.UNLOC), ConditionEvaluator.CONDITION_PORT_OF_LOAD_UNLOC);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.PORT_OF_LOAD, ValueType.COUNTRY_CODE), ConditionEvaluator.CONDITION_PORT_OF_LOAD_COUNTRY_CODE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKING_OFFICE, ValueType.UNLOC), ConditionEvaluator.CONDITION_BOOKING_OFFICE_UNLOC);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKING_OFFICE, ValueType.COUNTRY_CODE), ConditionEvaluator.CONDITION_BOOKING_OFFICE_COUNTRY_CODE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKERS_LOCATION, ValueType.COUNTRY_CODE), ConditionEvaluator.CONDITION_BOOKERS_LOCATION_COUNTRY_CODE);
        conditionRuleNames.put(String.format(keyNameFormat, TargetType.BOOKERS_LOCATION, ValueType.UNLOC), ConditionEvaluator.CONDITION_BOOKERS_LOCATION_UNLOC);
        return conditionRuleNames;
    }

    public static String getRuleName(TargetType targetType, ValueType valueType) {
        String keyName = String.format(keyNameFormat, targetType, valueType);
        return conditionRuleNameMap.getOrDefault(keyName, "");
    }
}
