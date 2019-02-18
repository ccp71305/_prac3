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
public class CanonicalRate implements RateOwnerSpecific, HasKey, EffectiveDateRange {
    private static final String EVERGREEN_SCAC = "EGLV";

    private String carrierRateId;

    private RateOwner rateOwner;
    private Carrier carrier;

    private CanonicalLocation origin;
    private CanonicalLocation destination;

    private CanonicalLocation portOfLoad;
    private CanonicalLocation portOfDischarge;

    private String contractNumber;
    private String contractAmendmentVersion;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveUntil;

    private String containerType;
    private String containerTypeDescription;
    private String containerDisplayCategory;

    private String serviceName;

    private String tradeLane;
    private String tradeLaneDescription;

    private String moveType;
    private String moveTypeDescription;

    private Integer transitTimeInDays;

    /**
     * for Evergreen can be populated from addons
     */
    @EnumAsString(TransportMode.class)
    private String originTransportMode;
    private String originTransportModeCode;

    @EnumAsString(TransportMode.class)
    private String destinationTransportMode;
    private String destinationTransportModeCode;

    private List<CanonicalLocation> transshipments;

    @DynamoDBIgnore
    public Integer getAmountOfTransshipments() {
        return transshipments == null ? 0 : transshipments.size();
    }

    @EnrichedOnOutbound
    private Money totalRate;

    private List<CanonicalCharge> charges;

    @Builder.Default
    private Boolean dangerousGoodsIndicator = false;

    @Builder.Default
    private Boolean reeferDryUseIndicator = false;

    private String calculationType;

    private String commodityCategory;

    private Customer nacCustomer;

    private List<String> includedCommodities;

    private List<String> excludedCommodities;

    private List<FreeTime> freeTimeExceptions;

    private String comments;

    private List<ViewParty> partiesWithViewRights;

    private List<String> rejectionReasons;

    private Audit audit;

    /**
     * DynamoDB specific declarations below
     */
    @DynamoDBHashKey
    private String hashKey;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = "search-index")
    private String searchHashKey;

    @DynamoDBIndexRangeKey(globalSecondaryIndexName = "search-index")
    private String searchRangeKey;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = "evergreen-search-index")
    private String evergreenSearchHashKey;

    @DynamoDBIndexRangeKey(globalSecondaryIndexName = "evergreen-search-index")
    private String evergreenSearchRangeKey;

    @DynamoDBVersionAttribute
    private Integer version;

    @DynamoDBIgnore
    @JsonIgnore
    public boolean isValid() {
        return effectiveFrom != null && effectiveUntil != null && !effectiveUntil.isBefore(effectiveFrom);
    }

    /**
     * When addons A and/or D combined with rate BC, routing will consist of the middle ports (B and/or C).
     */
    @DynamoDBIgnore
    public List<CanonicalLocation> getRouting() {
        List<CanonicalLocation> routing = new ArrayList<>();
        if (!origin.equals(portOfLoad)) {
            routing.add(portOfLoad);
        }
        if (!destination.equals(portOfDischarge)) {
            routing.add(portOfDischarge);
        }
        return routing;
    }

    public void setRouting(List<CanonicalLocation> routing) {
        //IGNORE
    }

    public void onRateDataValidated(RateDataValidated validData) {
        rateOwner = RateOwner.fromParticipant(validData.getRateOwner());
        carrier = Carrier.fromParticipant(validData.getCarrier());
        origin = CanonicalLocation.fromGeography(validData.getOrigin());
        destination = CanonicalLocation.fromGeography(validData.getDestination());
        containerTypeDescription = validData.getContainerType().getShortDescription();
        containerDisplayCategory = validData.getContainerType().getDisplayCategory();
        moveTypeDescription = validData.getMoveType().getDescription();
        portOfLoad = CanonicalLocation.fromGeography(validData.getPortOfLoad());
        portOfDischarge = CanonicalLocation.fromGeography(validData.getPortOfDischarge());
    }

    public void onRateRejected(List<String> reasons) {
        rejectionReasons = reasons;
    }

    public void assignKeys(IRateKeyFactory rateKeyFactory) {
        hashKey = rateKeyFactory.createHashKey(this);
        searchHashKey = rateKeyFactory.createSearchHashKey(this);
        searchRangeKey = rateKeyFactory.createSearchRangeKey(this);

        if (isCombinableWithAddons()) {
            evergreenSearchHashKey = rateKeyFactory.createEvergreenSearchHashKey(this);
            evergreenSearchRangeKey = rateKeyFactory.createEvergreenSearchRangeKey(this);
        }
    }

    private boolean isCombinableWithAddons() {
        return carrier.getScac().equals(EVERGREEN_SCAC)
                && origin.equals(portOfLoad) && destination.equals(portOfDischarge);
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
