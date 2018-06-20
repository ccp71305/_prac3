package com.inttra.mercury.rates.model;

import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.*;

import com.inttra.mercury.rates.utilities.LocalDateTypeConverter;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBTable(tableName = "rate")
public class Rate {

    @DynamoDBHashKey(attributeName = "uniqueId")
    private String uniqueId;

    @DynamoDBAttribute(attributeName = "carrierRateId")
    private String carrierRateId;

    @NotNull
    @DynamoDBAttribute(attributeName = "contractNumber")
    private String contractNumber;

    @DynamoDBAttribute(attributeName = "contractAmendmentVersion")
    private String contractAmendmentVersion;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @DynamoDBAttribute(attributeName = "effectiveFrom")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @DynamoDBAttribute(attributeName = "effectiveUntil")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveUntil;

    @NotNull
    @DynamoDBAttribute(attributeName = "carrier")
    private NetworkParticipant carrier;

    @NotNull
    @DynamoDBAttribute(attributeName = "rateOwner")
    private NetworkParticipant rateOwner;

    //can view
    @DynamoDBAttribute(attributeName = "partiesWithViewRights")
    private List<NetworkParticipant> partiesWithViewRights = new ArrayList<>();

    //customer for which nac rate has been established
    @DynamoDBAttribute(attributeName = "nacCustomer")
    private NetworkParticipant nacCustomer;

    @DynamoDBAttribute(attributeName = "serviceName")
    private String serviceName;

    @DynamoDBAttribute(attributeName = "tradeLaneName")
    private String tradeLaneName;

    @DynamoDBAttribute(attributeName = "serviceMode")
    private MoveType serviceMode;

    @NotNull
    private Location locationFrom;

    @NotNull
    private Location portOfLoad;

    @NotNull
    private Location portOfDischarge;

    @NotNull
    private Location locationTo;

    @DynamoDBAttribute(attributeName = "transitTimeInDays")
    private int transitTimeInDays;

    @DynamoDBAttribute(attributeName = "baseRate")
    private double baseRate;

    @DynamoDBAttribute(attributeName = "baseRateCurrency")
    private CurrencyCodeType baseRateCurrency;

    @DynamoDBAttribute(attributeName = "charges")
    private List<Charge> charges = new ArrayList<Charge>();

    @DynamoDBAttribute(attributeName = "containerType")
    private String containerType;

    @DynamoDBAttribute(attributeName = "isTransshipmentAllowed")
    private boolean isTransshipmentAllowed;


    @DynamoDBAttribute(attributeName = "dangerousGoodsIndicator")
    private boolean dangerousGoodsIndicator;

    @DynamoDBAttribute(attributeName = "reeferDryUseIndicator")
    private boolean dryGoodsIndicator;

    @DynamoDBAttribute(attributeName = "rateBasis")
    private RateBasisType rateBasis;

    @DynamoDBAttribute(attributeName = "calculationType")
    private CalculationType calculationType;

    @DynamoDBAttribute(attributeName = "includedCommodities")
    private List<String> includedCommodities;

    @DynamoDBAttribute(attributeName = "excludedCommodities")
    private List<String> excludedCommodities;

    @DynamoDBAttribute(attributeName = "comments")
    private String comments;

    @DynamoDBAttribute(attributeName = "freeTimeExceptions")
    private List<FreeTime> freeTimeExceptions;

    @DynamoDBVersionAttribute
    private Integer version;

}
