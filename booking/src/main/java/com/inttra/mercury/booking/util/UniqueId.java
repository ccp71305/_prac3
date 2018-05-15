package com.inttra.mercury.booking.util;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.joda.time.DateTime;

@DynamoDBTable(tableName = "UniqueId")
@Data
@NoArgsConstructor
@EqualsAndHashCode()
public class UniqueId implements Expires, DynamoHashKey<Long> {

    private Long dateTime;

    @DynamoDBAttribute
    private Long expiresOn;

    @DynamoDBIgnore
    private Long id;

    public UniqueId(Long id, Long dateTime, Long expiresOn) {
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
