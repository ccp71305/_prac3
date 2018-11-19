package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Types.RadioactivityType;
import com.inttra.mercury.booking.util.DoubleLengthValidator;
import javax.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class RadioactivityMeasure {

    @JsonIgnore
    @DynamoDBIgnore
    private static final String ERROR_999990 = "999990";

    private RadioactivityType type;

    @Valid
    @DoubleLengthValidator(max = 18 , message = ERROR_999990)
    private Double value;
}
