package com.inttra.mercury.cam.allocation.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AllocationRef {
    private String allocationId;
    private String supplyId;
    private String forecastId;
    private String distinguishedName;
    private int teuQuantity;

    public static AllocationRef from(Allocation allocation) {
        return AllocationRef.builder()
                .allocationId(allocation.getAllocationId())
                .distinguishedName(allocation.getDistinguishedName())
                .forecastId(allocation.getForecastId())
                .supplyId(allocation.getSupplyId())
                .build();
    }
}
