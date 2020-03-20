package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class SplitGoodsDetails {
    private String equipmentIdentifier;

    private Integer packageCount;

    private Weight grossWeight;

    private Volume grossVolume;
}
