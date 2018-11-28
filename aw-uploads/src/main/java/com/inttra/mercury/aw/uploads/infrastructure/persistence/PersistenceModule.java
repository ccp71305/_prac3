package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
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
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.AWSConfiguration;
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.AWSConfigurationBindings;

import javax.annotation.Nullable;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

public class PersistenceModule extends AbstractModule {
    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    AmazonDynamoDB createAmazonDDBClient(@Nullable @AWSConfigurationBindings.Dynamo AWSConfiguration awsConfiguration) {
        AmazonDynamoDBClientBuilder builder = AmazonDynamoDBClientBuilder.standard();

        if (awsConfiguration != null) {
            builder.withCredentials(
                    new AWSStaticCredentialsProvider(
                            new BasicAWSCredentials("fake", "fake")));
            builder.withEndpointConfiguration(
                    new AwsClientBuilder.EndpointConfiguration(
                            awsConfiguration.getEndpoint(),
                            awsConfiguration.getRegion()));
        }

        return builder.build();
    }

    @Provides
    @Singleton
    DynamoDBMapperConfig createDynamoConfig(PersistenceConfiguration persistenceConfiguration) {
        return DynamoDBMapperConfig.builder()
                .withTableNameOverride(
                        withTableNamePrefix(
                                persistenceConfiguration.getTablePrefix()))
                .build();
    }

    @Provides
    @Singleton
    DynamoDB createDynamoDB(AmazonDynamoDB dynamoDbClient) {
        return new DynamoDB(dynamoDbClient);
    }

    @Provides
    @Singleton
    DynamoDBMapper createMapper(AmazonDynamoDB dynamoDbClient, DynamoDBMapperConfig dynamoDBMapperConfig) {
        return new DynamoDBMapper(dynamoDbClient, dynamoDBMapperConfig);
    }

    @Provides
    @Singleton
    DynamoDBTableMapper<UploadStatusDynamoDB, String, ?> createUploadStatusTableMapper(DynamoDBMapper dynamoDBMapper) {
        return dynamoDBMapper.newTableMapper(UploadStatusDynamoDB.class);
    }
}
