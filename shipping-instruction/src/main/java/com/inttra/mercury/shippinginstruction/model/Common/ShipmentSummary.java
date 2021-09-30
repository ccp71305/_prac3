package com.inttra.mercury.shippinginstruction.model.Common;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@DynamoDBDocument
public class ShipmentSummary {
    private Integer totalContainerCount;
    private Integer totalPackageCount;
    private Double totalVolume;
    private Double totalWeight;
}
