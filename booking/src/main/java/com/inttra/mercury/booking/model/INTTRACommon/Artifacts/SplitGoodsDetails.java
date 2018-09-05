package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class SplitGoodsDetails {

    private String equipmentIdentifier;

    private Integer packageCount;

    @Valid
    private Weight grossWeight;

    @Valid
    private Volume grossVolume;
}
