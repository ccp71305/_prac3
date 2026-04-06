package com.inttra.mercury.booking.util;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.cloudsdk.database.annotation.TTL;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.converter.DateEpochSecondAttributeConverter;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeTypeConverter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.time.OffsetDateTime;
import java.util.Date;

/**
 * DynamoDB entity for generating unique IDs.
 * Migrated to AWS SDK 2.x Enhanced Client.
 */
@Table(name = "UniqueId")
@DynamoDbBean
@Data
@NoArgsConstructor
@EqualsAndHashCode
public class UniqueId implements Expires {

    private Long id;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime dateTime;

    @TTL
    private Date expiresOn;

    public UniqueId(Long id, OffsetDateTime dateTime, Date expiresOn) {
        this.id = id;
        this.dateTime = dateTime;
        this.expiresOn = expiresOn;
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public Long getId() {
        return this.id;
    }

    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    @DynamoDbAttribute("dateTime")
    public OffsetDateTime getDateTime() {
        return this.dateTime;
    }

    @Override
    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    @DynamoDbAttribute("expiresOn")
    public Date getExpiresOn() {
        return this.expiresOn;
    }

    /**
     * @deprecated Use getId() instead. Kept for backward compatibility.
     */
    @Deprecated
    @JsonIgnore
    public Long getHashKey() {
        return this.id;
    }

    /**
     * @deprecated Use setId() instead. Kept for backward compatibility.
     */
    @Deprecated
    public void setHashKey(Long hashKey) {
        this.id = hashKey;
    }
}