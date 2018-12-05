package com.inttra.atlantida.persistence;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.atlantida.AWSEndpointConfig;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

public class DynamoClientModule extends AbstractModule {
    private final AWSEndpointConfig testPurposeConfig;
    private final DynamoDbConfig dynamoDbConfig;

    public DynamoClientModule(
            DynamoDbConfig dynamoDbConfig,
            AWSEndpointConfig testPurposeConfig) {
        this.dynamoDbConfig = dynamoDbConfig;
        this.testPurposeConfig = testPurposeConfig;
    }

    public DynamoClientModule(DynamoDbConfig dynamoDbConfig) {
        this(dynamoDbConfig, null);
    }

    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    AmazonDynamoDB createAmazonDynamoDB() {
        AmazonDynamoDBClientBuilder builder = AmazonDynamoDBClientBuilder.standard();
        if (testPurposeConfig != null) {
            builder.withCredentials(
                    new AWSStaticCredentialsProvider(
                            new BasicAWSCredentials("fake", "fake")));
            builder.withEndpointConfiguration(
                    new AwsClientBuilder.EndpointConfiguration(
                            testPurposeConfig.getServiceEndpoint(),
                            "fake"));
        }
        return builder.build();
    }

    @Provides
    @Singleton
    DynamoDBMapperConfig createDynamoDBMapperConfig() {
        return DynamoDBMapperConfig.builder()
                .withTableNameOverride(
                        withTableNamePrefix(
                                dynamoDbConfig.getTablesPrefix()))
                .build();
    }

    @Provides
    @Singleton
    DynamoDB createDynamoDB(AmazonDynamoDB amazonDynamoDB) {
        return new DynamoDB(amazonDynamoDB);
    }

    @Provides
    @Singleton
    DynamoDBMapper createDynamoDBMapper(AmazonDynamoDB amazonDynamoDB, DynamoDBMapperConfig dynamoDBMapperConfig) {
        return new DynamoDBMapper(amazonDynamoDB, dynamoDBMapperConfig);
    }
}
