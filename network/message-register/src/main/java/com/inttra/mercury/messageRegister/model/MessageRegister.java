package com.inttra.mercury.messageRegister.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.cloudsdk.database.annotation.TTL;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.converter.DateEpochSecondAttributeConverter;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeTypeConverter;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeSerializer;
import com.inttra.mercury.messageRegister.support.Expires;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.time.OffsetDateTime;
import java.util.Date;

/**
 * Domain model for message register stored in DynamoDB.
 * Uses AWS SDK 2.x Enhanced Client annotations.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Table(name = "message_register")
@DynamoDbBean
public class MessageRegister implements Expires {

    private OffsetDateTime creationTime;
    @TTL(name="expirationTime")
    private Date expirationTime;
    private String id;
    private String status;

    public MessageRegister(String id, OffsetDateTime creationTime, Date expirationTime, String status) {
        this.id = id;
        this.creationTime = creationTime;
        this.expirationTime = expirationTime;
        this.status = status;
    }

    public MessageRegister(String id) {
        this.id = id;
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public String getId() {
        return id;
    }

    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    @JsonSerialize(using = OffsetDateTimeSerializer.class)
    public OffsetDateTime getCreationTime() {
        return creationTime;
    }

    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    public Date getExpirationTime() {
        return expirationTime;
    }
}