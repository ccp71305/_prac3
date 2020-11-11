package com.inttra.mercury.booking.common.validation;

import com.google.common.base.Strings;
import org.apache.commons.lang3.StringUtils;

public class TemperatureFormatValidationAndConversion {
    public final static String TEMP_FORMAT_REGEX1 = "^(-{0,1})(\\d{1,3})$";
    public final static String TEMP_FORMAT_REGEX2 = "^(-{0,1})(\\d{0,2})(\\.{1})(\\d{0,1})$";
    public final static String TEMP_FORMAT_REGEX3 = "^-?[1-9].*\\d.*\\d.*";
    public final static String TEMP_FORMAT_1 = "%02d";
    public final static String TEMP_FORMAT_2 = "%04.1f";

    public static String validateAndConvertValues(String inputTemparature) {
        if (isValidTemperatureFormat(inputTemparature)) {
            if (isAlreadyValidTempAndDoesNotNeedConversion(inputTemparature)) {
                return inputTemparature;
            }

            String mainDigits;
            String decimalDigits;
            String finalString;
            int decimalIndex = inputTemparature.indexOf('.');
            boolean negative = hasNegative(inputTemparature);

            if (decimalIndex != -1) {
                if (negative) {
                    mainDigits = inputTemparature.substring(1, decimalIndex);
                } else {
                    mainDigits = inputTemparature.substring(0, decimalIndex);
                }
                mainDigits = handleMainDigits(mainDigits, true);
                decimalDigits = inputTemparature.substring(decimalIndex);
                if (negative) {
                    finalString = "-" + mainDigits + decimalDigits;
                } else {
                    finalString = mainDigits + decimalDigits;
                }
            } else {
                if (negative) {
                    mainDigits = inputTemparature.substring(1);
                } else {
                    mainDigits = inputTemparature;
                }
                mainDigits = handleMainDigits(mainDigits, false);
                if (negative) {
                    finalString = "-" + mainDigits;
                } else {
                    finalString = mainDigits;
                }
            }
            return finalString;
        } else {
            return null;
        }
    }

    private static boolean hasNegative(String temperatureString) {
        return temperatureString.startsWith("-");
    }

    private static String handleMainDigits(String temperatureString, boolean hasDecimal) {
        if (StringUtils.isBlank(temperatureString)) {
            temperatureString = "0";
        }
        if (hasDecimal) {
            return String.format(TEMP_FORMAT_1, Integer.valueOf(temperatureString));
        } else {
            return String.format(TEMP_FORMAT_2, Float.valueOf(temperatureString));
        }
    }

    private static boolean isAlreadyValidTempAndDoesNotNeedConversion(String s) {
        return s.matches(TEMP_FORMAT_REGEX3);
    }

    private static boolean isValidTemperatureFormat(String s) {
        if (!Strings.isNullOrEmpty(s)) {
            return s.matches(TEMP_FORMAT_REGEX1) || s.matches(TEMP_FORMAT_REGEX2);
        }
        return false;
    }
}
