package com.inttra.mercury.booking.networkservices.subscription;


import com.google.common.base.Strings;
import com.inttra.mercury.booking.networkservices.subscription.model.Operator;
import com.inttra.mercury.booking.validation.ValidationRuleInfo;
import java.util.List;
import lombok.Getter;

public class ConditionEvaluator {

    public static final String CONDITION_PLACE_OF_RECEIPT_UNLOC = "placeOfReceiptUNLOC";
    public static final String CONDITION_PLACE_OF_RECEIPT_COUNTRY_CODE = "placeOfReceiptCountryCode";
    public static final String CONDITION_PORT_OF_LOAD_UNLOC = "portOfLoadUNLOC";
    public static final String CONDITION_PORT_OF_LOAD_COUNTRY_CODE = "portOfLoadCountryCode";
    public static final String CONDITION_BOOKING_OFFICE_UNLOC = "bookingOfficeUNLOC";
    public static final String CONDITION_BOOKING_OFFICE_COUNTRY_CODE = "bookingOfficeCountryCode";
    public static final String CONDITION_BOOKERS_LOCATION_COUNTRY_CODE = "bookerLocationCountryCode";

    @SuppressWarnings("unchecked")
    @ValidationRuleInfo(ruleName = CONDITION_PLACE_OF_RECEIPT_UNLOC)
    public boolean placeofCarrierReceiptUnlocEvaluation(String unloc , Operator operator, List<String> configuredValues) {
        return evaluateValue(unloc, operator, configuredValues);
    }

    @SuppressWarnings("unchecked")
    @ValidationRuleInfo(ruleName = CONDITION_PLACE_OF_RECEIPT_COUNTRY_CODE)
    public boolean placeOfCarrierReceiptCountryCodeEvaluation(String countryCode, Operator operator, List<String> configuredValues) {
        return evaluateValue(countryCode, operator, configuredValues);
    }

    @SuppressWarnings("unchecked")
    @ValidationRuleInfo(ruleName = CONDITION_PORT_OF_LOAD_UNLOC)
    public boolean portOfLoadUnlocEvaluation(String unloc , Operator operator, List<String> configuredValues) {
        return evaluateValue(unloc, operator, configuredValues);
    }

    @SuppressWarnings("unchecked")
    @ValidationRuleInfo(ruleName = CONDITION_PORT_OF_LOAD_COUNTRY_CODE)
    public boolean portOfLoadCountryCodeEvaluation(String countryCode, Operator operator, List<String> configuredValues) {
        return evaluateValue(countryCode, operator, configuredValues);
    }

    @SuppressWarnings("unchecked")
    @ValidationRuleInfo(ruleName = CONDITION_BOOKING_OFFICE_UNLOC)
    public boolean bookingOfficeUnlocEvaluation(String unloc , Operator operator, List<String> configuredValues) {
        return evaluateValue(unloc, operator, configuredValues);
    }

    @SuppressWarnings("unchecked")
    @ValidationRuleInfo(ruleName = CONDITION_BOOKING_OFFICE_COUNTRY_CODE)
    public boolean bookingOfficeCountryCodeEvaluation(String countryCode, Operator operator, List<String> configuredValues) {
        return evaluateValue(countryCode, operator, configuredValues);
    }

    @SuppressWarnings("unchecked")
    @ValidationRuleInfo(ruleName = CONDITION_BOOKERS_LOCATION_COUNTRY_CODE)
    public boolean bookerLocationCountryCodeEvaluation(String countryCode, Operator operator, List<String> configuredValues) {
        return evaluateValue(countryCode, operator, configuredValues);
    }

    private boolean evaluateValue(String sourceValue, Operator operator, List<String> configuredValues) {
        if (Strings.isNullOrEmpty(sourceValue)) {
            return false;
        }
        switch (operator) {
            case EQ:
            case IN:
                return configuredValues.contains(sourceValue);

            case CONTAINS:
                return configuredValues.stream().anyMatch(val -> val.contains(sourceValue));

            case NOT_EQ:
            case NOT_IN:
                return !configuredValues.contains(sourceValue);

            case STARTS_WITH:
                return configuredValues.stream().anyMatch(val -> val.startsWith(sourceValue));

            default:
                return false;
        }
    }
}
