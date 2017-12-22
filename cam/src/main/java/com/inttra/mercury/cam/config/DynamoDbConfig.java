package com.inttra.mercury.cam.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

public class DynamoDbConfig {
    private final AmazonDynamoDB client;
    private final DynamoDBMapperConfig dynamoDBMapperConfig;

    public DynamoDbConfig(AmazonDynamoDB client, String resourcePrefix) {
        this.client = client;

        dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameOverride(withTableNamePrefix(resourcePrefix))
                .build();
    }

    public DynamoDBMapper createMapper() {
        return new DynamoDBMapper(client, dynamoDBMapperConfig);
    }

    public String getTableName(Class<?> itemClass) {
        return dynamoDBMapperConfig.getTableNameResolver().getTableName(itemClass, dynamoDBMapperConfig);
    }
}
