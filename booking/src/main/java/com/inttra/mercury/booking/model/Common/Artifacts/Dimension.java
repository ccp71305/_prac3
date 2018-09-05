package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.util.DoubleLengthValidator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Size;


@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
public class Dimension {
    public static final String ERROR_999990 = "999990";

    private DimensionType type;

    @Valid
    @DoubleLengthValidator(max = 15 , message = ERROR_999990)
    private Double value;
}
