package com.inttra.mercury.cam.supply.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@DynamoDBDocument
public class SupplyDetails {
    @NotNull
    private Integer carrierParticipantId;

    @NotNull
    private String contractId;

    //TODO: trade-lane service is not yet implemented
    @NotNull
    private String tradeLane;

    @NotNull
    private Integer serviceId;

    @NotNull
    @DynamoDBTypeConvertedEnum
    private SupplyBy supplyBy;
}
