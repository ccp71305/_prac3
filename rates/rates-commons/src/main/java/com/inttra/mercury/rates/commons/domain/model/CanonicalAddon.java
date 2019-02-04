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
import com.inttra.mercury.rates.commons.domain.validation.AddonDataValidated;
import com.inttra.mercury.rates.commons.infrastructure.repository.IAddonKeyFactory;
import com.inttra.mercury.rates.commons.infrastructure.repository.LocalDateTypeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBTable(tableName = "addon")
@JsonIgnoreProperties(ignoreUnknown = true)
public class CanonicalAddon implements HasKey, EffectiveDateRange {
    private CanonicalLocation addOnLocation;
    private CanonicalLocation portLocation;

    private String containerType;

    private List<CanonicalCharge> charges;

    @EnumAsString(ServiceModeLocation.class)
    private String serviceMode;

    /**
     * Carrier service name
     */
    private String serviceName;

    @EnumAsString(TransportMode.class)
    private String transMode;

    /**
     * EG specific trade lane code
     */
    private String tradeLane;
    private String tradeLaneDescription;

    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;
    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveUntil;

    private String comments;
    private List<String> rejectionReasons;
    private Audit audit;

    @EnrichedOnOutbound
    private Money totalRate;

    /**
     * DynamoDB specific declarations below
     */
    @DynamoDBHashKey
    private String hashKey;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = "search-index")
    private String searchHashKey;

    @DynamoDBIndexRangeKey(globalSecondaryIndexName = "search-index")
    private String searchRangeKey;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = "search-addon-index")
    private String hashAddonLocationKey;

    @DynamoDBIndexRangeKey(globalSecondaryIndexName = "search-addon-index")
    private String searchAddonLocationKey;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = "search-port-index")
    private String hashPortLocationKey;

    @DynamoDBIndexRangeKey(globalSecondaryIndexName = "search-port-index")
    private String searchPortLocationKey;

    @DynamoDBVersionAttribute
    private Integer version;

    @DynamoDBIgnore
    @JsonIgnore
    public boolean isValid() {
        return effectiveFrom != null && effectiveUntil != null && !effectiveUntil.isBefore(effectiveFrom);
    }

    public void assignKeys(IAddonKeyFactory addonKeyFactory) {
        hashKey = addonKeyFactory.createHashKey(this);
        searchAddonLocationKey = addonKeyFactory.createSearchAddonKey(this);
        hashAddonLocationKey = addonKeyFactory.createHashAddonKey(this);
        searchPortLocationKey = addonKeyFactory.createSearchPortKey(this);
        hashPortLocationKey = addonKeyFactory.createHashPortKey(this);
        searchHashKey = addonKeyFactory.createSearchHashKey(this);
        searchRangeKey = addonKeyFactory.createSearchRangeKey(this);
    }

    public void updateAuditLog(UpdateLogItem auditItem) {
        if (audit == null) {
            audit = new Audit();
            audit.setChangeLog(new ArrayList<>());
        }
        audit.getChangeLog().add(auditItem);
    }

    public void onAddonDataValidated(AddonDataValidated validData) {
        addOnLocation = CanonicalLocation.fromGeography(validData.getAddonLocation());
        portLocation = CanonicalLocation.fromGeography(validData.getPortLocation());
    }

    public void onAddonRejected(List<String> reasons) {
        rejectionReasons = reasons;
    }
}
