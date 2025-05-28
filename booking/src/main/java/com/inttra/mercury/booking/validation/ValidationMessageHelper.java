package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.model.Common.Artifacts.Dimension;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

@NoArgsConstructor
public class ValidationMessageHelper {
    
    public static String resolveOOGErrorMessage(Optional<OptionalValidation> oogDimensionsRule, OutOfGaugeDetails outOfGaugeDetails) {
        StringBuilder builder = new StringBuilder();
        DimensionType commonDim = getCommonDimensionType(outOfGaugeDetails);
        for(Condition condition : oogDimensionsRule.get().getConditions()) {
            String displayVal = condition.getValues().get(0);
            if(condition.getTargetType() == TargetType.OOG_LENGTH) {
                DimensionType dim = getDimensionType(commonDim, outOfGaugeDetails.getLength());
                displayVal = getDisplayVal(condition, displayVal, dim);
                builder.append("Length: ").append(displayVal).append(" ").append(dim).append(", ");
            }
            else if(condition.getTargetType() == TargetType.OOG_WIDTH){
                DimensionType dim = getDimensionType(commonDim, outOfGaugeDetails.getWidth());
                displayVal = getDisplayVal(condition, displayVal, dim);
                builder.append("Width: ").append(displayVal).append(" ").append(dim).append(", ");
            }
            else if(condition.getTargetType() == TargetType.OOG_HEIGHT){
                DimensionType dim = getDimensionType(commonDim, outOfGaugeDetails.getHeight());
                displayVal = getDisplayVal(condition, displayVal, dim);
                builder.append("Height: ").append(displayVal).append(" ").append(dim).append(", ");
            }
        }
        String msg = builder.toString();
        return StringUtils.removeEnd(msg.trim(),",");
    }

    private static String getDisplayVal(Condition condition, String displayVal, DimensionType dim) {
        if (StringUtils.isNumeric(displayVal)) {
            displayVal = convertToInputUOM(condition, dim, Double.parseDouble(displayVal)).toString();
        }
        return displayVal;
    }

    private static DimensionType getDimensionType(DimensionType commonDimType, Dimension dimension) {
        DimensionType dimensionType = commonDimType;
        if (dimension != null && dimension.getType() != null) {
            dimensionType = dimension.getType();
        }
        return dimensionType;
    }

    private static DimensionType getCommonDimensionType(OutOfGaugeDetails outOfGaugeDetails) {
        DimensionType commonDim = null;
        if(outOfGaugeDetails.getLength() != null && outOfGaugeDetails.getLength().getType() != null) {
            commonDim = outOfGaugeDetails.getLength().getType();
        }else if (outOfGaugeDetails.getWidth() != null && outOfGaugeDetails.getWidth().getType() != null){
            commonDim = outOfGaugeDetails.getWidth().getType();
        }else if (outOfGaugeDetails.getHeight() != null && outOfGaugeDetails.getHeight().getType() != null){
            commonDim = outOfGaugeDetails.getHeight().getType();
        }
        return commonDim;
    }

    private static Double convertToInputUOM(Condition condition, DimensionType dim, Double displayVal) {
        if(dim != null && !dim.toString().equalsIgnoreCase(condition.getValueType().toString())){
            switch(condition.getValueType()){
                case METER :
                    displayVal = convertFromMetre(dim,displayVal);
                    break;
                case FEET :
                    displayVal = convertFromFeet(dim,displayVal);
                    break;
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
}
