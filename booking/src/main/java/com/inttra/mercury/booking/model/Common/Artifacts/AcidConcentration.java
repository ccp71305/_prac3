package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AcidConcentrationType;

import jakarta.validation.constraints.Size;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class AcidConcentration {
    public static final String ERROR_999990 = "999990";

    @ApiModelProperty(value = "Unit indicating percentage of acid to water. Required if value is provided.")
    private AcidConcentrationType type;

    @Size(max = 18, message = ERROR_999990)
    @ApiModelProperty(value = "The percentage of acid to water. Required if type is provided. min 0 max 18")
    private String value;
    
    // value is invalid if precision exceeds 4 places, contains more than one decimal and contains commas
    public static boolean isInvalidValue (String stringValue) {
        return (stringValue.contains(",") || (stringValue.contains(".") && (stringValue.length() - stringValue.indexOf(".") - 1) > 3));
    }

}
