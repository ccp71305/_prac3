package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class Weight {
    public static final String ERROR_999990 = "999990";

    @ApiModelProperty(value = "Weight Unit.")
    private WeightType weightType;

    @Size(max = 18, message = ERROR_999990)
    @ApiModelProperty(value = "Weight Value is required if Weight Unit is provided.")
    private String weightValue;

    // weight is invalid if precision exceeds 3 places, contains more than one decimal and contains commas
    public static boolean isInvalidWeight (String stringWeightValue) {
        return (stringWeightValue.contains(",") || (stringWeightValue.contains(".") && (stringWeightValue.length() - stringWeightValue.indexOf(".") - 1) > 3));
    }
}
