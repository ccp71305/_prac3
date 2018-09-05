package com.inttra.mercury.cfast.ddbmodel;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Pattern;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
public class SupplyDetails {
    private static final String TRADE_LANE_PATTERN = "(AF|AS|EU|OC|NA|SA)-(AF|AS|EU|OC|NA|SA)";
    public static final String TRADE_LANE_INVALID_MSG = "is invalid, should consist of 2 continent codes separated by dash: AF-EU";

    private Integer carrierParticipantId;
    private String carrierName;

    private String contractId;
    private String contractNumber;
    @DynamoDBIgnore
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate contractFrom;
    @DynamoDBIgnore
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate contractUntil;


    @Pattern(regexp = TRADE_LANE_PATTERN, message = TRADE_LANE_INVALID_MSG)
    private String tradeLane;

    private Integer serviceId;
    private String serviceName;

    @DynamoDBTypeConvertedEnum
    private SupplyBy supplyBy;

    private String comments;
}
