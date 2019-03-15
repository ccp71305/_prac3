package com.inttra.mercury.kibisis.api.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBTable(tableName = "ThingsDataTable")
public class ThingData {
    @DynamoDBHashKey
    private String thingId;
    @DynamoDBRangeKey
    private Long time;
    private Double lat;
    private Double lng;
    private Integer vbatt;

    private Long receiveTime;
}
