package com.inttra.mercury.shipment.loader.config;

import lombok.Data;

import java.io.Serializable;

@Data
public class DynamoConfig implements Serializable {
    private String dynamoBookingTableName;
    private String dynamoSiTableName;
    private String dynamoThroughputRead;
    private String dynamoThroughputReadPercent;
    private String dynamoThroughputWrite;
    private String dynamoThroughputWritePercent;
    private String dynamoServiceName;
    private String dynamoEndpoint;
    private String dynamoRegionId;
    private String mapredOutputFormat;
    private String mapredInputFormat;
}
