package com.inttra.mercury.cam.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import lombok.Getter;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

public class DynamoDbConfig {
    private final AmazonDynamoDB client;

    @Getter
    private final DynamoDBMapperConfig dynamoDBMapperConfig;

    private final String resourcePrefix;

    public DynamoDbConfig(AmazonDynamoDB client, String resourcePrefix) {
        this.client = client;
        this.resourcePrefix = resourcePrefix;

        dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withConsistentReads(DynamoDBMapperConfig.ConsistentReads.EVENTUAL)
                .withTableNameOverride(withTableNamePrefix(this.resourcePrefix))
                .build();
    }

    public DynamoDBMapper createMapper() {
        return new DynamoDBMapper(client, dynamoDBMapperConfig);
    }

    public String getTableName(Class<?> itemClass) {
        return new DynamoDBMapperConfig.DefaultTableNameResolver().getTableName(itemClass, dynamoDBMapperConfig);
    }

    public AmazonDynamoDB getClient() {
        return client;
    }

    public String getResourcePrefix() {
        return resourcePrefix;
    }
}
