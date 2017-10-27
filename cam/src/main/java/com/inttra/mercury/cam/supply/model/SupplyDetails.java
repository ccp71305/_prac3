package com.inttra.mercury.cam.supply.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
public class SupplyDetails {
    private static final String TRADE_LANE_PATTERN = "(AF|AS|EU|OC|NA|SA)-(AF|AS|EU|OC|NA|SA)";
    public static final String TRADE_LANE_INVALID_MSG = "is invalid, should consist of 2 continent codes separated by dash: AF-EU";

    @NotNull
    private Integer carrierParticipantId;
    private String carrierName;

    @NotNull
    private String contractId;
    private String contractNumber;

    @NotNull
    @Pattern(regexp = TRADE_LANE_PATTERN, message = TRADE_LANE_INVALID_MSG)
    private String tradeLane;

    @NotNull
    private Integer serviceId;
    private String serviceName;

    @NotNull
    @DynamoDBTypeConvertedEnum
    private SupplyBy supplyBy;
}
