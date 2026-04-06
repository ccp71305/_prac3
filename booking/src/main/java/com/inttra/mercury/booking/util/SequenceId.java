package com.inttra.mercury.booking.util;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@DynamoDBTable(tableName = "SequenceId")
@Data
@NoArgsConstructor
@EqualsAndHashCode()

public class SequenceId implements DynamoHashKey<String> {

    @DynamoDBIgnore
    private String keyId;

    private Long id;

    private Long version;

    public SequenceId(String keyId, Long id, Long version) {
        this.keyId = keyId;
        this.id = id;
        this.version = version;
    }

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

    @DynamoDBVersionAttribute
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version;}

    @DynamoDBAttribute(attributeName="id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
}