package com.inttra.mercury.booking.template.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.cloudsdk.database.annotation.TTL;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.converter.DateEpochSecondAttributeConverter;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeTypeConverter;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.OffsetDateTime;
import java.util.Date;

/**
 * DynamoDB entity for Template summary information.
 * Migrated to AWS SDK 2.x Enhanced Client.
 */
@Table(name = "Template")
@DynamoDbBean
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TemplateSummary implements Expires {

    private String hashKey;
    private String sortKey;
    private String name;
    @TTL
    private Date expiresOn;
    private Integer carrierId;
    private String carrierName;
    private String portOfDischargeLocationCode;
    private String portOfDischargeLocationName;
    private String lastModifiedByFullName;
    private OffsetDateTime lastModifiedDateUtc;
    private OffsetDateTime lastUsedDateUtc;
    private String formatVersion;

    public TemplateSummary(User createdBy, OffsetDateTime createdDateUtc, String name, String formatVersion) {
        this.hashKey = String.valueOf(createdBy.getCompanyId());
        this.sortKey = calcSortKey(name);
        this.name = name;
        this.expiresOn = new Date((Date.from(createdDateUtc.plusDays(366).toInstant()).getTime() / 1000) * 1000);
        this.lastModifiedByFullName = createdBy.calcFullName();
        this.lastModifiedDateUtc = createdDateUtc;
        this.formatVersion = formatVersion;
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("hashKey")
    public String getHashKey() {
        return hashKey;
    }

    @DynamoDbSortKey
    @DynamoDbAttribute("sortKey")
    public String getSortKey() {
        return sortKey;
    }

    @DynamoDbAttribute("name")
    public String getName() {
        return name;
    }

    @Override
    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    @DynamoDbAttribute("expiresOn")
    public Date getExpiresOn() {
        return expiresOn;
    }

    @DynamoDbAttribute("carrierId")
    public Integer getCarrierId() {
        return carrierId;
    }

    @DynamoDbAttribute("carrierName")
    public String getCarrierName() {
        return carrierName;
    }

    @DynamoDbAttribute("portOfDischargeLocationCode")
    public String getPortOfDischargeLocationCode() {
        return portOfDischargeLocationCode;
    }

    @DynamoDbAttribute("portOfDischargeLocationName")
    public String getPortOfDischargeLocationName() {
        return portOfDischargeLocationName;
    }

    @DynamoDbAttribute("lastModifiedByFullName")
    public String getLastModifiedByFullName() {
        return lastModifiedByFullName;
    }

    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    @DynamoDbAttribute("lastModifiedDateUtc")
    public OffsetDateTime getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    @DynamoDbAttribute("lastUsedDateUtc")
    public OffsetDateTime getLastUsedDateUtc() {
        return lastUsedDateUtc;
    }

    @DynamoDbAttribute("formatVersion")
    public String getFormatVersion() {
        return formatVersion;
    }

    public static String calcSortKey(String name) {
        return String.format("s_%s", name);
    }
}
