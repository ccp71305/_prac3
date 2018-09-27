package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;

public class ProvisionedWriteCapacityReader {
    private final AmazonDynamoDB amazonDynamoDB;
    private final String tableName;
    private int provisionedWriteCapacity = 0;

    ProvisionedWriteCapacityReader(AmazonDynamoDB amazonDynamoDB, String tableName) {
        this.amazonDynamoDB = amazonDynamoDB;
        this.tableName = tableName;
    }

    boolean hasChanged() {
        int newProvisionedWriteCapacity = readProvisionedWriteCapacity(tableName);
        if (newProvisionedWriteCapacity != provisionedWriteCapacity) {
            provisionedWriteCapacity = newProvisionedWriteCapacity;
            return true;
        }
        return false;
    }

    int provisionedWriteCapacity() {
        return provisionedWriteCapacity;
    }

    private int readProvisionedWriteCapacity(String tableName) {
        return amazonDynamoDB.describeTable(tableName)
                .getTable()
                .getProvisionedThroughput()
                .getWriteCapacityUnits().intValue();
    }
}
