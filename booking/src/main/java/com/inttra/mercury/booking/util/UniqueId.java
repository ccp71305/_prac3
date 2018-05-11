package com.inttra.mercury.booking.util;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.joda.time.DateTime;

@DynamoDBTable(tableName = "UniqueId")
@Data
@NoArgsConstructor
@EqualsAndHashCode()
public class UniqueId implements DynamoHashKey<String> {

    @DynamoDBIgnore
    private DateTime dateTime;

    @DynamoDBAttribute
    private String id;

    public UniqueId(String id) {
        this.id = id;
    }

    public UniqueId(String id, DateTime dateTime) {
        this.dateTime = dateTime;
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
