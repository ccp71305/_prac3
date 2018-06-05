package com.inttra.mercury.booking.networkservices.subscription.model;

import com.inttra.mercury.booking.networkservices.subscription.ConditionEvaluator;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionHelper;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Condition {
    private TargetType targetType;

    private Operator operator;

    private ValueType valueType;

    private List<String> values;


    public boolean evaluateCondition(String sourceValue) {
        final String ruleName = SubscriptionHelper.getRuleName(targetType, valueType);
        switch (ruleName) {
            case  ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_UNLOC:
                return ConditionEvaluator.placeofCarrierReceiptUnlocEvaluation(sourceValue, operator, values);

            case ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_COUNTRY_CODE:
                return ConditionEvaluator.placeOfCarrierReceiptCountryCodeEvaluation(sourceValue, operator, values);

            case ConditionEvaluator.CONDITION_PORT_OF_LOAD_UNLOC:
                return ConditionEvaluator.portOfLoadUnlocEvaluation(sourceValue, operator, values);

            case ConditionEvaluator.CONDITION_PORT_OF_LOAD_COUNTRY_CODE:
                return ConditionEvaluator.portOfLoadCountryCodeEvaluation(sourceValue, operator, values);

            case ConditionEvaluator.CONDITION_BOOKING_OFFICE_UNLOC:
                return ConditionEvaluator.bookingOfficeUnlocEvaluation(sourceValue, operator, values);

            case ConditionEvaluator.CONDITION_BOOKING_OFFICE_COUNTRY_CODE:
                return ConditionEvaluator.bookingOfficeCountryCodeEvaluation(sourceValue, operator, values);

            case ConditionEvaluator.CONDITION_BOOKERS_LOCATION_UNLOC:
                return ConditionEvaluator.bookerLocationUnlocEvaluation(sourceValue, operator, values);

            case ConditionEvaluator.CONDITION_BOOKERS_LOCATION_COUNTRY_CODE:
                return ConditionEvaluator.bookerLocationCountryCodeEvaluation(sourceValue, operator, values);

                default:
                    return false;
        }
    }

}
