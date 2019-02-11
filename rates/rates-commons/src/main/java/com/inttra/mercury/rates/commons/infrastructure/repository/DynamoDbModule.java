package com.inttra.mercury.rates.commons.infrastructure.repository;


import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.AddonRepository;
import com.inttra.mercury.rates.commons.infrastructure.RateRepository;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.Duration;

@Slf4j
public class DynamoDbModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(RateRepository.class).to(RateRepositoryFacade.class);
        bind(AddonRepository.class).to(AddonRepositoryFacade.class);
        bind(IRateKeyFactory.class).to(RateKeyFactory.class);
        bind(IAddonKeyFactory.class).to(AddonKeyFactory.class);
    }

    @Provides
    ProvisionedWriteCapacityPeriodicReader createProvisionedWriteCapacityPeriodicReader(
            Clock clock,
            AmazonDynamoDB amazonDynamoDB,
            DynamoDBMapperConfig dynamoDBMapperConfig) {
        return new ProvisionedWriteCapacityPeriodicReader(
                Timer.createExpiredTimer(clock, Duration.ofMinutes(1)),
                new ProvisionedWriteCapacityReader(
                        amazonDynamoDB,
                        tableName(CanonicalRate.class, dynamoDBMapperConfig)
                )
        );
    }

    @Provides
    @Singleton
    DynamoDBTableMapper<CanonicalRate, String, ?> createRatesTableMapper(DynamoDBMapper dynamoDBMapper) {
        return dynamoDBMapper.newTableMapper(CanonicalRate.class);
    }

    @Provides
    @Singleton
    DynamoDBTableMapper<CanonicalAddon, String, ?> createAddonsTableMapper(DynamoDBMapper dynamoDBMapper) {
        return dynamoDBMapper.newTableMapper(CanonicalAddon.class);
    }

    private String tableName(Class<?> clazz, DynamoDBMapperConfig dynamoDBMapperConfig) {
        if (dynamoDBMapperConfig.getTableNameResolver() == null) {
            return DynamoDBMapperConfig.DefaultTableNameResolver.INSTANCE.getTableName(clazz, dynamoDBMapperConfig);
        }
        return dynamoDBMapperConfig.getTableNameResolver().getTableName(clazz, dynamoDBMapperConfig);
    }
}
