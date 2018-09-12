package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class SplitGoodsDetails {
    public static final String ERROR_999990 = "999990";

    @Size(max = 17, message = ERROR_999990)
    private String equipmentIdentifier;

    @Max(99999999)
    private Integer packageCount;

    @Valid
    private Weight grossWeight;

    @Valid
    private Volume grossVolume;
}
