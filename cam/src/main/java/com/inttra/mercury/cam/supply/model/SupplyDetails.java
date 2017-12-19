package com.inttra.mercury.cam.supply.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
public class SupplyDetails {
    private static final String TRADE_LANE_PATTERN = "(AF|AS|EU|OC|NA|SA)-(AF|AS|EU|OC|NA|SA)";
    public static final String TRADE_LANE_INVALID_MSG = "is invalid, should consist of 2 continent codes separated by dash: AF-EU";

    @NotNull(message = ErrorMessages.CARRIER_INVALID)
    private Integer carrierParticipantId;
    private String carrierName;

    @NotNull(message = ErrorMessages.CONTRACT_IS_REQUIRED)
    private String contractId;
    private String contractNumber;
    @DynamoDBIgnore
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate contractFrom;
    @DynamoDBIgnore
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate contractUntil;


    @NotNull(message = ErrorMessages.TRADE_LANE_INVALID)
    @Pattern(regexp = TRADE_LANE_PATTERN, message = TRADE_LANE_INVALID_MSG)
    private String tradeLane;

    @NotNull(message = ErrorMessages.CARRIER_SERVICE_INVALID)
    private Integer serviceId;
    private String serviceName;

    @NotNull
    @DynamoDBTypeConvertedEnum
    private SupplyBy supplyBy;

    @Size(max = 1024, message = "Comments are too long.")
    private String comments;
}
