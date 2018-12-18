package com.inttra.mercury.booking.networkservices.subscription.model;

import com.inttra.mercury.booking.networkservices.subscription.ConditionEvaluator;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionHelper;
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
public class Condition {
    protected static final String STR_EMPTY = "";
    private TargetType targetType;

    private Operator operator;

    private ValueType valueType;

    private List<String> values;


    public boolean evaluateCondition(Map<String, String> sourceValueMap) {
        final String ruleName = SubscriptionHelper.getRuleName(targetType, valueType);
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

            case ConditionEvaluator.CONDITION_BOOKING_STATE:
                result =  ConditionEvaluator.bookingStateEvaluation(sourceValue, operator, values);
                break;

            case ConditionEvaluator.CONDITION_IS_DGS_BOOKING:
                result =  ConditionEvaluator.isDGSBooking(sourceValue, operator, values);
                break;

            case ConditionEvaluator.CONDITION_BOOKING_SOURCE:
                result = ConditionEvaluator.bookingSourceEvaluation(sourceValue, operator, values);
                break;

            case ConditionEvaluator.CONDITION_BOOKER_INTTRACOMPANYID:
                result = ConditionEvaluator.bookerInttraCompanyIdEvaluation(sourceValue, operator, values);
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
