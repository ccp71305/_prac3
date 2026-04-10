package com.inttra.mercury.booking.carrierspotrates.model.canonical;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.dynamodb.converter.AuditAttributeConverter;
import com.inttra.mercury.booking.dynamodb.converter.SpotRatesAttributeConverter;
import com.inttra.mercury.cloudsdk.database.annotation.GsiConfig;
import com.inttra.mercury.cloudsdk.database.annotation.TTL;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.converter.DateEpochSecondAttributeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;

import java.util.Date;

/**
 * DynamoDB entity for storing spot rates detail information.
 * Migrated to AWS SDK 2.x Enhanced Client.
 */
@Table(name = "SpotRatesDetail")
@DynamoDbBean
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SpotRatesDetail implements Expires {

    public static final String SPOT_RATE_ID_INDEX = "SPOT_RATE_ID_INDEX";

    private String spotRateKey;
    private Audit audit;
    private String carrierId;
    private SpotRates spotRates;
    private String carrierResponse;
    @TTL
    private Date expiresOn;
    private String spotRateId;

    public SpotRatesDetail(String spotRateKey, String spotRateId, Date expiresOn) {
        this.spotRateKey = spotRateKey;
        this.spotRateId = spotRateId;
        setExpiresOn(expiresOn);
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("spotRateKey")
    public String getSpotRateKey() {
        return spotRateKey;
    }

    @DynamoDbConvertedBy(AuditAttributeConverter.class)
    @DynamoDbAttribute("audit")
    public Audit getAudit() {
        return audit;
    }

    @DynamoDbAttribute("carrierId")
    public String getCarrierId() {
        return carrierId;
    }

    @DynamoDbConvertedBy(SpotRatesAttributeConverter.class)
    @DynamoDbAttribute("spotRates")
    public SpotRates getSpotRates() {
        return spotRates;
    }

    @DynamoDbAttribute("carrierResponse")
    public String getCarrierResponse() {
        return carrierResponse;
    }

    @Override
    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    @DynamoDbAttribute("expiresOn")
    public Date getExpiresOn() {
        return this.expiresOn;
    }

    public void setExpiresOn(Date expiresOn) {
        if (expiresOn != null) {
            // Drop millisecond precision
            expiresOn.setTime((expiresOn.getTime() / 1000) * 1000);
        }
        this.expiresOn = expiresOn;
    }

    @GsiConfig(indexName = SPOT_RATE_ID_INDEX, projection = ProjectionType.KEYS_ONLY)
    @DynamoDbSecondaryPartitionKey(indexNames = SPOT_RATE_ID_INDEX)
    @DynamoDbAttribute("spotRateId")
    public String getSpotRateId() {
        return spotRateId;
    }

    /**
     * @deprecated Use getSpotRateKey() instead. Kept for backward compatibility.
     */
    @Deprecated
    @JsonIgnore
    public String getHashKey() {
        return spotRateKey;
    }

    /**
     * @deprecated Use setSpotRateKey() instead. Kept for backward compatibility.
     */
    @Deprecated
    public void setHashKey(String hashKey) {
        this.spotRateKey = hashKey;
    }
}
