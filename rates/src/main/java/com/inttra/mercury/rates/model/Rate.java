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
@DynamoDBDocument
public class Rate {


    @DynamoDBHashKey(attributeName = "uniqueId")
    private String uniqueId;
    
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

    //customer for which nac rate has been established
    @DynamoDBAttribute(attributeName = "nacCustomerName")
    private String nacCustomerName;


    @DynamoDBAttribute(attributeName = "nacCustomerAlias")
    private String nacCustomerAlias;

    //data owner
    @NotNull
    @DynamoDBAttribute(attributeName = "networkParticipantId")
    private Integer networkParticipantId;

    @DynamoDBAttribute(attributeName = "networkParticipantName")
    private String networkParticipantName;

    @DynamoDBAttribute(attributeName = "networkParticipantAlias")
    private String networkParticipantAlias;

    //can view
    @DynamoDBAttribute(attributeName = "partiesWithViewRights")
    private List<String> partiesWithViewRights = new ArrayList<>();

    @NotNull
    @DynamoDBAttribute(attributeName = "carrierParticipantId")
    private Integer carrierParticipantId;

    @NotNull
    @DynamoDBAttribute(attributeName = "carrierName")
    private String carrierName;

    @NotNull
    @DynamoDBAttribute(attributeName = "scac")
    private String scac;

    @DynamoDBAttribute(attributeName = "tradeLaneName")
    private String tradeLaneName;

    @DynamoDBAttribute(attributeName = "serviceName")
    private String serviceName;

    @DynamoDBAttribute(attributeName = "serviceMode")
    private MoveType serviceMode;


    @NotNull
    private Location locationFrom;

    @NotNull
    private Location locationTo;

    @DynamoDBAttribute(attributeName = "includedCommodityTypeNames")
    private List<String> includedCommodityTypeNames = new ArrayList<String>();

    @DynamoDBAttribute(attributeName = "excludedCommodityTypeNames")
    private List<String> excludedCommodityTypeNames = new ArrayList<String>();

    @DynamoDBAttribute(attributeName = "freightType")
    private String freightType;

    @DynamoDBAttribute(attributeName = "containerTypeCode")
    private String containerTypeCode;


    @DynamoDBAttribute(attributeName = "baseRate")
    private double baseRate;

    @DynamoDBAttribute(attributeName = "transitTimeInDays")
    private int transitTimeInDays;

    @DynamoDBAttribute(attributeName = "currencyCode")
    private CurrencyCodeType currencyCode;

    @DynamoDBAttribute(attributeName = "areTransshipmentsAllowed")
    private boolean areTransshipmentsAllowed;

    @DynamoDBAttribute(attributeName = "comments")
    private String comments;

    @DynamoDBAttribute(attributeName = "charges")
    private List<Charge> charges = new ArrayList<Charge>();

    @DynamoDBAttribute(attributeName = "calculationType")
    private CalculationType calculationType;

    @DynamoDBAttribute(attributeName = "rateBasis")
    private RateBasisType rateBasis;

    @DynamoDBAttribute(attributeName = "tarrifCategory")
    private TariffCategoryType tariffCategory;

    @DynamoDBVersionAttribute
    private Integer version;



}
