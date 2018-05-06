package com.inttra.mercury.booking.util;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = "UniqueId")
@Data
@NoArgsConstructor
@EqualsAndHashCode()
public class UniqueId implements DynamoHashAndSortKey<String, String> {
    public static final String ID_INDEX = "id_index";

    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = ID_INDEX)
    private String id;

    public UniqueId(String id) {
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

    @Override
    @JsonIgnore
    @DynamoDBAttribute(attributeName = "id")
    public String getSortKey() {
        return this.id;
    }

    @Override
    public void setSortKey(String sortKey) {
        this.id = sortKey;
    }
}
