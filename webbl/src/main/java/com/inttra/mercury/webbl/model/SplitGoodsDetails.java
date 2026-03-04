package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDbBean
public class SplitGoodsDetails {
    private String equipmentIdentifier;

    private Integer packageCount;

    private Weight grossWeight;

    private Volume grossVolume;
}
