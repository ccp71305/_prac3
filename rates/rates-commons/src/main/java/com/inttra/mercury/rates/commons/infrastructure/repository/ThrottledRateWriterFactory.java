package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.common.util.concurrent.RateLimiter;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class ThrottledRateWriterFactory {
    private final AmazonDynamoDB amazonDynamoDB;
    private final DynamoDBMapper dynamoDBMapper;
    private final DynamoDBMapperConfig dynamoDBMapperConfig;
    private final PodConfiguration podConfiguration;

    @Inject
    ThrottledRateWriterFactory(
            AmazonDynamoDB amazonDynamoDB,
            DynamoDBMapper dynamoDBMapper,
            DynamoDBMapperConfig dynamoDBMapperConfig,
            PodConfiguration podConfiguration) {
        this.amazonDynamoDB = amazonDynamoDB;
        this.dynamoDBMapper = dynamoDBMapper;
        this.dynamoDBMapperConfig = dynamoDBMapperConfig;
        this.podConfiguration = podConfiguration;
    }

    public ThrottledRateWriter create() {
        String tableName = tableName(CanonicalRate.class);

        int provisionedWriteCapacity = provisionedWriteCapacity(tableName);
        log.debug("Provisioned write capacity of table " + tableName + " is " + provisionedWriteCapacity + " for "
                + podConfiguration.getNumberOfApplicationInstances() + " writer(s)");

        RateLimiter rateLimiter = RateLimiter.create(
                provisionedWriteCapacity / podConfiguration.getNumberOfApplicationInstances()
        );

        return new ThrottledRateWriter(dynamoDBMapper, rateLimiter);
    }

    private String tableName(Class<?> clazz) {
        if (dynamoDBMapperConfig.getTableNameResolver() == null) {
            return DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(clazz, dynamoDBMapperConfig);
        }
        return dynamoDBMapperConfig.getTableNameResolver().getTableName(clazz, dynamoDBMapperConfig);
    }

    private int provisionedWriteCapacity(String tableName) {
        return amazonDynamoDB.describeTable(tableName)
                .getTable()
                .getProvisionedThroughput()
                .getWriteCapacityUnits().intValue();
    }
}
