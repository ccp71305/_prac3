package com.inttra.mercury.cam.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import lombok.NonNull;

public final class DynamoDbUtilities {
    public static int get90PercentOfWCUFor(Class<?> classItem, @NonNull AmazonDynamoDB client, @NonNull DynamoDbConfig config) {
        String tableName = config.getTableName(classItem);
        Long writeCapacityUnits = client.describeTable(tableName)
                .getTable().getProvisionedThroughput()
                .getWriteCapacityUnits();
        int floor = (int) (Math.floor(writeCapacityUnits * 0.9));
        return floor == 0 ? 1 : floor;
    }
}
