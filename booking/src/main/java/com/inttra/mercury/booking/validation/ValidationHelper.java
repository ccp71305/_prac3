package com.inttra.mercury.booking.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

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

    public static String resolveOOGErrorMessage(Optional<OptionalValidation> oogDimensionsRule,OutOfGaugeDetails outOfGaugeDetails) {
        StringBuilder builder = new StringBuilder();
        for(Condition condition : oogDimensionsRule.get().getConditions()) {
            String displayVal = condition.getValues().get(0);
            if(condition.getTargetType() == TargetType.OOG_LENGTH) {
                DimensionType dim = outOfGaugeDetails.getLength().getType();
                if (StringUtils.isNumeric(displayVal)) {
                    displayVal = convertToInputUOM(condition, dim, Double.parseDouble(displayVal)).toString();
                }
                builder.append("Length: ").append(displayVal).append(" ").append(dim).append(", ");
            }
            else if(condition.getTargetType() == TargetType.OOG_WIDTH){
                DimensionType dim = outOfGaugeDetails.getWidth().getType();
                if (StringUtils.isNumeric(displayVal)) {
                    displayVal = convertToInputUOM(condition, dim, Double.parseDouble(displayVal)).toString();
                }
                builder.append("Width: ").append(displayVal).append(" ").append(dim).append(", ");
            }
            else if(condition.getTargetType() == TargetType.OOG_HEIGHT){
                DimensionType dim = outOfGaugeDetails.getHeight().getType();
                if (StringUtils.isNumeric(displayVal)) {
                    displayVal = convertToInputUOM(condition, dim, Double.parseDouble(displayVal)).toString();
                }
                builder.append("Height: ").append(displayVal).append(" ").append(dim).append(", ");
            }
        }
        String msg = builder.toString();
        return StringUtils.removeEnd(msg.trim(),",");
    }

    private static Double convertToInputUOM(Condition condition, DimensionType dim, Double displayVal) {
        if(dim != null && !dim.toString().equalsIgnoreCase(condition.getValueType().toString())){
            switch(condition.getValueType()){
                case METER :
                    displayVal = convertFromMetre(dim,displayVal);
                case FEET :
                    displayVal = convertFromFeet(dim,displayVal);
                default:
                    break;
            }
        }
        return displayVal;
    }

    private static Double convertFromFeet(DimensionType dim, Double feet) {
        Double convertedVal = feet;
        switch (dim) {
            case Inch: 
                convertedVal = feet * 12;
                break;
            case Centimeter: 
                convertedVal = feet * 30.48;
                break;
            case Meter: // Meters to feet
                convertedVal = feet * 0.3048;
                break;
            default:
                break;
        }
        return (double)Math.round(convertedVal);
    }

    private static Double convertFromMetre(DimensionType dim, Double metres) {
        Double convertedVal = metres;
        switch (dim) {
            case Inch: 
                convertedVal = metres * 39.3701;
                break;
            case Centimeter: 
                convertedVal = metres * 100;
                break;
            case Feet: 
                convertedVal = metres * 3.28084;
                break;
            default:
                break;
        }
        return (double)Math.round(convertedVal);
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
                feet = value * 3.28084;
                break;
            default:
                break;
        }
        // Round off to the nearest whole number
        return (double)Math.round(feet);
        // return feet;
    }

    public static Double convertToMetre(DimensionType type,Double value){
        Double metre = value;
        switch (type) {
            case Feet: // feet to metre
                metre = value * 0.3048;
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
