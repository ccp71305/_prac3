package com.inttra.mercury.kibisis.api.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@DynamoDBTable(tableName = "ThingsTable")
public class Thing {
    @DynamoDBHashKey
    private String thingId;
}
