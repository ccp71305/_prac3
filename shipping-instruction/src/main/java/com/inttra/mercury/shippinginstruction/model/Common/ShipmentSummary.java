package com.inttra.mercury.shippinginstruction.model.Common;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@DynamoDBDocument
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentSummary {
    private Integer totalContainerCount;
    private Integer totalPackageCount;
    private Double totalVolume;
    private Double totalWeight;
}
