package com.inttra.mercury.rates.commons.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.rates.commons.domain.validation.RateDataValidated;
import com.inttra.mercury.rates.commons.infrastructure.repository.IRateKeyFactory;
import com.inttra.mercury.rates.commons.infrastructure.repository.LocalDateTypeConverter;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBTable(tableName = "rate")
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "Rate", description = "Describes rate's charges")
public class CanonicalRate implements RateOwnerSpecific, HasKey, EffectiveDateRange {
    public static final String EVERGREEN_SCAC = "EGLV";

    @ApiModelProperty(value = "Rate-supplier specific rate identifier. Optional")
    private String carrierRateId;

    @ApiModelProperty(value = "Defines owner of the rate")
    private RateOwner rateOwner;

    @ApiModelProperty(value = "Carrier, supplier of the rate")
    private Carrier carrier;

    @ApiModelProperty(value = "Origin location (can be inland)")
    private CanonicalLocation origin;

    @ApiModelProperty(value = "Destination location (can be inland)")
    private CanonicalLocation destination;

    @ApiModelProperty(value = "Port of load, next after origin. Optional")
    private CanonicalLocation portOfLoad;

    @ApiModelProperty(value = "Port of discharge, before destination. Optional")
    private CanonicalLocation portOfDischarge;

    @ApiModelProperty(value = "Negotiated rate contract number")
    private String contractNumber;

    @ApiModelProperty(value = "Contract version. Optional")
    private String contractAmendmentVersion;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "Effective from", example = "2019-03-15")
    private LocalDate effectiveFrom;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "Effective until", example = "2019-03-15")
    private LocalDate effectiveUntil;

    @ApiModelProperty(value = "Container type", example = "22G0")
    private String containerType;

    @ApiModelProperty(value = "Provides description for container type", example = "20 Standard Dry")
    private String containerTypeDescription;

    @ApiModelProperty(value = "Defines container display category", example = "General Purpose")
    private String containerDisplayCategory;

    @ApiModelProperty(value = "Carrier service name")
    private String serviceName;

    @ApiModelProperty(value = "Carrier-specific trade lane", example = "E1E")
    private String tradeLane;

    @DynamoDBIgnore
    @ApiModelProperty(value = "Trade lane full name", example = "EUROPE (NORTH) - FAR EAST")
    private String tradeLaneDescription;

    @ApiModelProperty(value = "Move type/Service type code", example = "PORT_TO_DOOR")
    private String moveType;
    @ApiModelProperty(value = "Move type/Service type code description", example = "Port To Door")
    private String moveTypeDescription;

    @ApiModelProperty(value = "Number of days in transit")
    private Integer transitTimeInDays;

    /**
     * for Evergreen can be populated from addons
     */
    @EnumAsString(TransportMode.class)
    @ApiModelProperty(value = "Origin transport mode", allowableValues = "RAIL, TRUCK, BARGE, RAIL_TRUCK, BARGE_TRUCK")
    private String originTransportMode;
    @ApiModelProperty(value = "Origin transport mode", allowableValues = "Rail, Truck, Barge, Rail+Truck, Barge+Truck")
    private String originTransportModeCode;

    @EnumAsString(TransportMode.class)
    @ApiModelProperty(value = "Destination transport mode", allowableValues = "RAIL, TRUCK, BARGE, RAIL_TRUCK, BARGE_TRUCK")
    private String destinationTransportMode;
    @ApiModelProperty(value = "Destination transport mode", allowableValues = "Rail, Truck, Barge, Rail+Truck, Barge+Truck")
    private String destinationTransportModeCode;

    @ApiModelProperty(value = "Transshipment locations")
    private List<CanonicalLocation> transshipments;

    @DynamoDBIgnore
    public Integer getAmountOfTransshipments() {
        return transshipments == null ? 0 : transshipments.size();
    }

    @EnrichedOnOutbound
    @ApiModelProperty(value = "Total cost of rate with charges in base currency (USD)")
    private Money totalRate;

    @ApiModelProperty(value = "List of charges")
    private List<CanonicalCharge> charges;

    @Builder.Default
    @ApiModelProperty(value = "Dangerous goods if true")
    private Boolean dangerousGoodsIndicator = false;

    @Builder.Default
    @ApiModelProperty(value = "Non Operating Refeer (NOR) if true")
    private Boolean reeferDryUseIndicator = false;

    @ApiModelProperty(value = "Defines calculation type", allowableValues = "UNITARY, PERCENTAGE, FIXED, TEU, METRIC_TON")
    private String calculationType;

    @ApiModelProperty(value = "Defines commodity category", allowableValues = "FAK, NAC")
    private String commodityCategory;

    @ApiModelProperty(value = "Defines nac customer")
    private Customer nacCustomer;

    @ApiModelProperty(value = "Included commodities", example = "WOOD, PAPER")
    private List<String> includedCommodities;

    @ApiModelProperty(value = "Excluded commodities", example = "WOOD, PAPER")
    private List<String> excludedCommodities;

    @ApiModelProperty(hidden = true)
    private List<FreeTime> freeTimeExceptions;

    @ApiModelProperty(value = "Defines comments for rate")
    private String comments;

    @ApiModelProperty(hidden = true)
    private List<ViewParty> partiesWithViewRights;

    @ApiModelProperty(value = "Provides list of rate rejection reason if rate was not ingested")
    private List<String> rejectionReasons;

    @ApiModelProperty(value = "Provides rate audit information")
    private Audit audit;

    /**
     * DynamoDB specific declarations below
     */
    @DynamoDBHashKey
    @ApiModelProperty(value = "Reserved for internal usage")
    private String hashKey;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = "search-index")
    @ApiModelProperty(value = "Reserved for internal usage")
    private String searchHashKey;

    @DynamoDBIndexRangeKey(globalSecondaryIndexName = "search-index")
    @ApiModelProperty(value = "Reserved for internal usage")
    private String searchRangeKey;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = "evergreen-search-index")
    @ApiModelProperty(value = "Reserved for internal usage")
    private String evergreenSearchHashKey;

    @DynamoDBIndexRangeKey(globalSecondaryIndexName = "evergreen-search-index")
    @ApiModelProperty(value = "Reserved for internal usage")
    private String evergreenSearchRangeKey;

    @DynamoDBVersionAttribute
    @ApiModelProperty(value = "Reserved for internal usage")
    private Integer version;

    @DynamoDBIgnore
    @JsonIgnore
    public boolean isValid() {
        return effectiveFrom != null && effectiveUntil != null && !effectiveUntil.isBefore(effectiveFrom);
    }

    /**
     * When addons A and/or D combined with rate BC, routing will consist of the middle ports (B and/or C).
     */
    @EnrichedOnOutbound
    private List<CanonicalLocation> routing;

    public void onRateDataValidated(RateDataValidated validData) {
        rateOwner = RateOwner.fromParticipant(validData.getRateOwner());
        carrier = Carrier.fromParticipant(validData.getCarrier());
        origin = CanonicalLocation.fromGeography(validData.getOrigin());
        destination = CanonicalLocation.fromGeography(validData.getDestination());
        containerTypeDescription = validData.getContainerType().getShortDescription();
        containerDisplayCategory = validData.getContainerType().getDisplayCategory();
        moveTypeDescription = validData.getMoveType().getDescription();
        portOfLoad = validData.getPortOfLoad() != null ? CanonicalLocation.fromGeography(validData.getPortOfLoad()) : null;
        portOfDischarge = validData.getPortOfDischarge() != null ? CanonicalLocation.fromGeography(validData.getPortOfDischarge()) : null;
    }

    public void onRateRejected(List<String> reasons) {
        rejectionReasons = reasons;
    }

    public void assignKeys(IRateKeyFactory rateKeyFactory) {
        hashKey = rateKeyFactory.createHashKey(this);
        searchHashKey = rateKeyFactory.createSearchHashKey(this);
        searchRangeKey = rateKeyFactory.createSearchRangeKey(this);
        evergreenSearchHashKey = rateKeyFactory.createEvergreenSearchHashKey(this);
        evergreenSearchRangeKey = rateKeyFactory.createEvergreenSearchRangeKey(this);
    }

    public void updateAuditLog(UpdateLogItem auditItem) {
        if (audit == null) {
            audit = new Audit();
            audit.setMetaData(new HashMap<>());
            audit.setChangeLog(new ArrayList<>());
        }
        audit.getChangeLog().add(auditItem);
    }

    public void addAuditMetaData(String key, Object any) {
        if (audit == null) {
            audit = new Audit();
            audit.setMetaData(new HashMap<>());
            audit.setChangeLog(new ArrayList<>());
        }
        audit.getMetaData().put(key, any);
    }
}
