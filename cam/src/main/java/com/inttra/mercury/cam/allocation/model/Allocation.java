package com.inttra.mercury.cam.allocation.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
@EqualsAndHashCode(of = {"supplyId", "forecastId"})
public class Allocation {

    private String allocationId;

    private String supplyId;

    private String forecastId;

    private int quantity;

    private double bookedTEU;

    private String fFReferenceNumber;

    private String inttraReferenceNumber;

}
