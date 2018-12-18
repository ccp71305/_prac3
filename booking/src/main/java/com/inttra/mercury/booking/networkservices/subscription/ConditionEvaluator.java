package com.inttra.mercury.booking.networkservices.subscription;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.networkservices.subscription.model.Operator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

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

    public static boolean bookerInttraCompanyIdEvaluation(String sourceInttraCompanyId, Operator operator, List<String> inttraCompanyIdList) {
        return evaluateValue(sourceInttraCompanyId, operator, inttraCompanyIdList);
    }

    public static boolean bookingSourceEvaluation(String bookingSource, Operator operator, List<String> bookingSources) {
        return evaluateValue(bookingSource, operator, bookingSources);
    }

    public static boolean isDGSBooking(String isDGSBookingBooleanString, Operator operator, List<String> isDGSBookingBooleanStringValues) {
        isDGSBookingBooleanString = isDGSBookingBooleanString.toUpperCase();
        isDGSBookingBooleanStringValues = isDGSBookingBooleanStringValues.stream().map(val -> val.toUpperCase()).collect(Collectors.toList());
        return evaluateValue(isDGSBookingBooleanString, operator, isDGSBookingBooleanStringValues);
    }

    public static boolean bookingStateEvaluation(String bookingState, Operator operator, List<String> bookingStates) {
        return evaluateValue(bookingState, operator, bookingStates);
    }

    public static boolean contextCodeEvaluation(String contextCode, Operator operator, List<String> contextCodes) {
        return evaluateValue(contextCode, operator, contextCodes);
    }
    public static boolean placeofCarrierReceiptUnlocEvaluation(String unloc , Operator operator, List<String> configuredValues) {
        return evaluateValue(unloc, operator, configuredValues);
    }

    public static boolean placeOfCarrierReceiptCountryCodeEvaluation(String countryCode, Operator operator, List<String> configuredValues) {
        return evaluateValue(countryCode, operator, configuredValues);
    }

    public static boolean portOfLoadUnlocEvaluation(String unloc , Operator operator, List<String> configuredValues) {
        return evaluateValue(unloc, operator, configuredValues);
    }

    public static boolean portOfLoadCountryCodeEvaluation(String countryCode, Operator operator, List<String> configuredValues) {
        return evaluateValue(countryCode, operator, configuredValues);
    }

    public static boolean bookingOfficeUnlocEvaluation(String unloc , Operator operator, List<String> configuredValues) {
        return evaluateValue(unloc, operator, configuredValues);
    }

    public static boolean bookingOfficeCountryCodeEvaluation(String countryCode, Operator operator, List<String> configuredValues) {
        return evaluateValue(countryCode, operator, configuredValues);
    }

    public static boolean bookerLocationUnlocEvaluation(String unloc , Operator operator, List<String> configuredValues) {
        return evaluateValue(unloc, operator, configuredValues);
    }

    public static boolean bookerLocationCountryCodeEvaluation(String countryCode, Operator operator, List<String> configuredValues) {
        return evaluateValue(countryCode, operator, configuredValues);
    }

    private static boolean evaluateValue(String sourceValue, Operator operator, List<String> configuredValues) {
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
