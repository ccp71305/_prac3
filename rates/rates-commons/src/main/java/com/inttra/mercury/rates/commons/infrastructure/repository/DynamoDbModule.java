package com.inttra.mercury.rates.commons.infrastructure.repository;


import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.RateRepository;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

public class DynamoDbModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(RateRepository.class).to(RateRepositoryFacade.class);
        bind(IRateKeyFactory.class).to(RateKeyFactory.class);
    }

    @Provides
    @Singleton
    ThrottledRateWriter createThrottledRateWriter(ThrottledRateWriterFactory throttledRateWriterFactory) {
        return throttledRateWriterFactory.create();
    }

    @Provides
    @Singleton
    AmazonDynamoDB createAmazonDDBClient(DynamoDbOptions dynamoDbOptions) {
        return AmazonDynamoDBClientBuilder.standard()
                .withCredentials(getCredentialsProvider(dynamoDbOptions))
                .withEndpointConfiguration(getEndpointConfiguration(dynamoDbOptions))
                .build();
    }

    @Provides
    @Singleton
    DynamoDBMapperConfig createDynamoConfig(DynamoDbOptions applicationConfig) {
        final String prefix = (applicationConfig.getTablesPrefix() != null) ? applicationConfig.getTablesPrefix() : "";

        return DynamoDBMapperConfig.builder()
                .withTableNameOverride(withTableNamePrefix(prefix))
                .build();
    }

    @Provides
    @Singleton
    DynamoDBMapper createMapper(AmazonDynamoDB dynamoDbClient, DynamoDBMapperConfig dynamoDBMapperConfig) {
        return new DynamoDBMapper(dynamoDbClient, dynamoDBMapperConfig);
    }

    @Provides
    @Singleton
    DynamoDBTableMapper<CanonicalRate, String, ?> createRatesTableMapper(DynamoDBMapper dynamoDBMapper) {
        return dynamoDBMapper.newTableMapper(CanonicalRate.class);
    }

    @Provides
    @Singleton
    DynamoDB createDynamoDB(AmazonDynamoDB dynamoDbClient) {
        return new DynamoDB(dynamoDbClient);
    }


    private AwsClientBuilder.EndpointConfiguration getEndpointConfiguration(DynamoDbOptions dynamoDbOptions) {
        if (dynamoDbOptions.getServiceEndpoint() != null && dynamoDbOptions.getSigningRegion() != null) {
            return new AwsClientBuilder.EndpointConfiguration(dynamoDbOptions.getServiceEndpoint(), dynamoDbOptions.getSigningRegion());
        }
        return null;
    }

    private AWSCredentialsProvider getCredentialsProvider(DynamoDbOptions dynamoDbOptions) {
        if (dynamoDbOptions.getServiceEndpoint() != null && dynamoDbOptions.getSigningRegion() != null) {
            return new AWSStaticCredentialsProvider(new BasicAWSCredentials("fake", "fake"));
        }
        return new DefaultAWSCredentialsProviderChain();
    }
}
