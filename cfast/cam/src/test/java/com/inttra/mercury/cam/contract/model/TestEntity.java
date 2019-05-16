package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.inttra.mercury.cam.core.model.Versioned;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBTable(tableName = "TEST_ENTITY")
public class TestEntity implements Versioned {
    public TestEntity(String id, int attribute1, String attribute2) {
        this.id = id;
        this.attribute1 = attribute1;
        this.attribute2 = attribute2;
    }

    @DynamoDBHashKey
    private String id;

    @DynamoDBAttribute
    private int attribute1;

    @DynamoDBAttribute
    private String attribute2;

    @DynamoDBVersionAttribute
    private Integer version;
}

