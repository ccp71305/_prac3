package com.inttra.mercury.booking.bridge.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.bridge.dynamo.Expires;
import com.inttra.mercury.cloudsdk.database.annotation.TTL;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.converter.DateEpochSecondAttributeConverter;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.util.Date;

/**
 * XlogDetail entity for DynamoDB operations.
 * <p>
 * Uses AWS SDK v2 Enhanced Client with cloud-sdk annotations.
 * </p>
 */
@Data
@Builder
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Table(name = "XlogDetail")
@DynamoDbBean
public class XlogDetail implements Expires {

    private String xlogId;

    private Date createdDate;
	
    @TTL(name = "expiresOn")
    private Date expiresOn;

    public XlogDetail(String xlogId, Date createdDate, Date expiresOn) {
        this.xlogId = xlogId;
        this.createdDate = createdDate;
        setExpiresOn(expiresOn);
    }

    /**
     * Returns the partition key (xlog ID).
     *
     * @return the xlog ID
     */
    @DynamoDbPartitionKey
    public String getXlogId() {
        return xlogId;
    }

    /**
     * Returns the created date with epoch second conversion.
     *
     * @return the created date
     */
    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    public Date getCreatedDate() {
        return createdDate;
    }

    /**
     * Returns the expiration date with epoch second conversion.
     *
     * @return the expiration date
     */
    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    public Date getExpiresOn() {
        return expiresOn;
    }

    public void setExpiresOn(Date expiresOn) {
        // drop millisec precision
        if (expiresOn != null) {
            expiresOn.setTime((expiresOn.getTime() / 1000) * 1000);
        }
        this.expiresOn = expiresOn;
    }

}
