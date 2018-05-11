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

@DynamoDBTable(tableName = "UniqueId")
@Data
@NoArgsConstructor
@EqualsAndHashCode()
public class UniqueId implements DynamoHashKey<String> {

    @DynamoDBIgnore
    private String taskId;

    @DynamoDBAttribute
    private Long id;

    public UniqueId(String taskId) {
        this.taskId = taskId;
    }

    public UniqueId(String taskId, Long id) {
        this.taskId = taskId;
        this.id = id;
    }

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "taskId")
    public String getHashKey() {
        return this.taskId;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.taskId = hashKey;
    }
}
