package com.inttra.mercury.rates.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.rates.infrastructure.repository.LocalDateTypeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBTable(tableName = "rate")
public class CanonicalRate implements RateOwnerSpecific {
    private String trackingId;
    private String carrierRateId;

    private RateOwner rateOwner;
    private Carrier carrier;

    private Location origin;
    private Location destination;

    private String contractNumber;
    private String contractAmendmentVersion;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveDate;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expirationDate;

    private String containerType;

    private int serviceId;

    private String serviceName;

    private String tradeLane;

    @DynamoDBTypeConvertedEnum
    private MoveType moveType;

    private int transitTimeInDays;

    private int amountOfTransshipments;

    private Money totalRate;

    private Money baseRate;

    private List<Charge> charges;

    private boolean isTransshipmentAllowed;

    private boolean dangerousGoodsIndicator;

    private boolean reeferDryUseIndicator;

    @DynamoDBTypeConvertedEnum
    private RateBasis rateBasis;

    @DynamoDBTypeConvertedEnum
    private CalculationType calculationType;

    @DynamoDBTypeConvertedEnum
    private CommodityCategory commodityCategory;

    private Customer nacCustomer;

    private List<String> includedCommodities;

    private List<String> excludedCommodities;

    private List<FreeTime> freeTimeExceptions;

    private String comments;

    private List<ViewParty> partiesWithViewRights;

    /**
     * Service info fields below
     */
    private List<String> validationErrors;

    @JsonIgnore
    @DynamoDBIgnore
    public boolean isValid() {
        return validationErrors == null || validationErrors.isEmpty();
    }

    /**
     * DynamoDB specific declarations below
     */
    @DynamoDBHashKey
    private String hashKey;

    @DynamoDBRangeKey
    private String rangeKey;

    @DynamoDBVersionAttribute
    private Integer version;
}
