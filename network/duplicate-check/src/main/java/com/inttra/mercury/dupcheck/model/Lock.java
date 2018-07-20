package com.inttra.mercury.dupcheck.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dupcheck.support.DateToEpochSecond;
import com.inttra.mercury.dupcheck.support.Expires;
import com.inttra.mercury.dupcheck.support.OffsetDateTimeTypeConverter;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Date;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "duplicate_check")
public class Lock implements Expires, DynamoHashKey<String> {

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime creationTime;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expirationTime;

    @DynamoDBIgnore
    private String id;

    @DynamoDBAttribute
    private String status;


    public Lock(String id, OffsetDateTime creationTime, Date expirationTime, String status) {
        this.id = id;
        this.creationTime = creationTime;
        this.expirationTime = expirationTime;
        this.status = status;
    }

    public Lock(String id) {
        this.id = id;
    }


    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "id")
    public String getHashKey() {
        return this.id;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.id = hashKey;
    }
}