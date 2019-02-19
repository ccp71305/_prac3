package com.inttra.mercury.booking.util;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = "SequenceId")
@Data
@NoArgsConstructor
@EqualsAndHashCode()
@Builder
public class SequenceId implements DynamoHashKey<String> {

    @DynamoDBIgnore
    private String keyId;

    @DynamoDBAttribute
    private Long id;

    public SequenceId(String keyId, Long id) {
        this.keyId = keyId;
        this.id = id;
    }

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "keyId")
    public String getHashKey() {
        return this.keyId;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.keyId = hashKey;
    }
}