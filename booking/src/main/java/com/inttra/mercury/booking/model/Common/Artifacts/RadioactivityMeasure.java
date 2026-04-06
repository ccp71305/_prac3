package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Types.RadioactivityType;

import jakarta.validation.constraints.Size;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@Builder
public class RadioactivityMeasure {
    public static final String ERROR_999990 = "999990";

    @ApiModelProperty(value = "The radioactivity unit of measurement.")
    private RadioactivityType type;

    @Size(max = 18, message = ERROR_999990)
    private String value;
    
    // value is invalid if precision exceeds 4 places, contains more than one decimal and contains commas
    public static boolean isInvalidValue (String stringValue) {
        return (stringValue.contains(",") || (stringValue.contains(".") && (stringValue.length() - stringValue.indexOf(".") - 1) > 3));
    }

}
