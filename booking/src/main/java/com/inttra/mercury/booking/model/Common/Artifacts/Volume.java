package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;


@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class Volume {
    public static final String ERROR_999990 = "999990";

    private VolumeType volumeType;

    @Size(max = 18, message = ERROR_999990)
    private double volumeValue;
}
