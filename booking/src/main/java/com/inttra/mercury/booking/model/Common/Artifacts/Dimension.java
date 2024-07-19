package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.util.DoubleLengthValidator;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;


@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class Dimension {
    public static final String ERROR_999990 = "999990";

    @ApiModelProperty(value = "Must be present if value is provided")
    private DimensionType type;

    @Valid
    @DoubleLengthValidator(max = 15 , message = ERROR_999990)
    @ApiModelProperty(value = "Must be present if type is provided. allows decimal value.")
    private Double value;
}
