package com.inttra.mercury.kibisis.api.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBTable(tableName = "things")
public class Thing {
    @DynamoDBHashKey
    private String thingId;

    private Boolean connected;

    private Long lastUpdateTime;

    private LastReading lastReading;
}
