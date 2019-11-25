package com.inttra.mercury.rates.spot.util;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.rates.spot.dynamodb.DateToEpochSecond;
import com.inttra.mercury.rates.spot.dynamodb.Expires;
import com.inttra.mercury.rates.spot.dynamodb.OffsetDateTimeTypeConverter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Date;

@DynamoDBTable(tableName = "UniqueId")
@Data
@NoArgsConstructor
@EqualsAndHashCode()
public class UniqueId implements Expires, DynamoHashKey<Long> {

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime dateTime;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBIgnore
    private Long id;

    public UniqueId(Long id, OffsetDateTime dateTime, Date expiresOn) {
        this.dateTime = dateTime;
        this.id = id;
        this.expiresOn = expiresOn;
    }

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "id")
    public Long getHashKey() {
        return this.id;
    }

    @Override
    public void setHashKey(Long hashKey) {
        this.id = hashKey;
    }
}
