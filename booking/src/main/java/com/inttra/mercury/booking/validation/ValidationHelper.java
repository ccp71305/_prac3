package com.inttra.mercury.booking.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@NoArgsConstructor
public class ValidationHelper {

    @Getter
    private DateValidations dateValidations;

    // Regex -> One or more digits + "." (dot) +  1-2 digits EG: XX.XXX
    static final String REGEX_2_DEC_POINT = "^(\\d+)(\\.)(\\d{1,2})$";

    // Regex -> Zero or more digits + "." (dot) +  1-3 digits EG: XX.XXX
    static final String REGEX_3_DEC_POINT = "^(\\d*)(\\.)(\\d{1,3})$";

    // Regex -> Zero digits + "." (dot) +  1-3 digits EG: XX.XXX
    static final String REGEX_0_DIGIT_WITH_DEC_POINT = "^(\\.)(\\d{1,})$";

    static final String REGEX_4_DEC_POINT = "^(\\d*)(\\.)(\\d{1,4})$";

    // REGEX -> One or more numerical values only. EG:XXXXXXX
    static final String REGEX_POS_NUMBER = "^\\d+$";

    // REGEX -> non-zero positive whole numbers
    static final String REGEX_POS_NUMBER_EXCLUDING_ZERO = "^[1-9]\\d*$";


    @Inject
    public ValidationHelper(DateValidations dateValidations) {
        this.dateValidations = dateValidations;
    }

    public List<ValidationError> checkForDateRange(Date date , MessageSupport messageSupport, String errorCode) {
        if(date != null && dateValidations.isValidDateValue(date) && !dateValidations.isDateWithinRange(date)) {
            return Arrays.asList(ValidationError.builder(messageSupport,errorCode).datevalue(date.getDateValue())
                    .systemdate(dateValidations.getSystemDate()).build());
        }
        return Collections.emptyList();
    }

    public List<ValidationError> checkForDateRange(LocationDate date , MessageSupport messageSupport, String errorCode) {
        if(date != null && dateValidations.isValidDateValue(date) && !dateValidations.isDateWithinRange(date)) {
            return Arrays.asList(ValidationError.builder(messageSupport,errorCode).datevalue(date.getDateValue())
                    .systemdate(dateValidations.getSystemDate()).build());
        }
        return Collections.emptyList();
    }

    public boolean checkForPositiveWholeNumber(String numberValue) {
        // Note: Check for null or empty value in the source.
        return numberValue.matches(REGEX_POS_NUMBER);
    }

    public boolean checkForPositiveWholeNumberExcludingZero(String numberValue) {
        return numberValue.matches(REGEX_POS_NUMBER_EXCLUDING_ZERO);
    }

    public boolean checkForThreeDecimalPoint(String numberValue) {
        // Note: Check for null or empty value in the source.
        return numberValue.matches(REGEX_3_DEC_POINT);
    }

    public boolean checkForFourDecimalPoint(String numberValue) {
        return numberValue.matches(REGEX_4_DEC_POINT);
    }

    public boolean checkForTwoDecimalPoint(String numberValue) {
        return numberValue.matches(REGEX_2_DEC_POINT);
    }

    public boolean checkForDecimalPointWithZeroDigit(String numberValue) {
        // Note: Check for null or empty value in the source.
        return numberValue.matches(REGEX_0_DIGIT_WITH_DEC_POINT);
    }


    public static Double convertToFeet(DimensionType type, Double value){
        Double feet = value;
        
        switch (type) {
            case Inch: // Inches to feet
                feet = value / 12;
                break;
            case Centimeter: // Centimeters to feet
                feet = value / 30.48;
                break;
            case Meter: // Meters to feet
                /**
                 *  This is a custom conversion since ZIM requested specific 253/830 combo.
                 *  Actually 253 metres is 830.052 feet. We can do Math.round on this to equate to 830,
                 *  but when the value becomes 253.1 (which according to greater than logic is invalid) ,
                 *  the conversion to feet gives 830.38058 feet. 
                 *  This when rounded off still becomes 830 feet and the booking will get submitted.
                 *  To avoid this we are directly converting the custom value and 
                 *  keeping other converted values as is without rounding to adhere to logic.
                 *  Vice versa is done for feet to metre.
                 */
                if(value==253.0){ 
                    feet = 830.0;
                }else {
                    feet = value * 3.28084;
                }
                break;
            default:
                break;
        }
        
         return feet;
        // Round off to the nearest whole number
        //return (double)Math.ceil(feet);
    }

    public static Double convertToMetre(DimensionType type,Double value){
        Double metre = value;
        switch (type) {
            case Feet: // feet to metre
                if(value==830.0){
                    metre = 253.0;
                }else {
                    metre = value * 0.3048;
                }
                break;
            case Centimeter: // Centimeters to metre
                metre = value / 100.0;
                break;
            case Inch: // inch to metre
                metre = value * 0.0254;
                break;
            default:
                break;
        }
        // Round off to the nearest whole number
        //return (double) Math.round(metre);
        return metre;
    }
}
