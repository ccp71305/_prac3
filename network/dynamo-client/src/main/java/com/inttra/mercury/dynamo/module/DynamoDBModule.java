package com.inttra.mercury.dynamo.module;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClient;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClientOptions;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.google.inject.AbstractModule;
import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.setup.Environment;

import java.util.concurrent.TimeUnit;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

public class DynamoDBModule extends AbstractModule {

    private final ApplicationConfiguration config;
    private final Environment environment;

    public DynamoDBModule(ApplicationConfiguration config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {

        final AmazonDynamoDB dynamoDbClient = AmazonDynamoDBClientBuilder.standard()
            .withRegion(Regions.US_EAST_1)
            .withCredentials(new DefaultAWSCredentialsProviderChain())
            .build();

        final AmazonDynamoDBLockClient dynamoDBLockClient = new AmazonDynamoDBLockClient(
            AmazonDynamoDBLockClientOptions.builder(dynamoDbClient, config.getDynamoDBPrefix() + LockClient.LOCK_TABLE)
                .withTimeUnit(TimeUnit.SECONDS)
                .withLeaseDuration(30L)
                .withHeartbeatPeriod(3L)
                .withCreateHeartbeatBackgroundThread(true)
                .build());

        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";
        final DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
            .withTableNameOverride(withTableNamePrefix(prefix))
            .build();
        final DynamoDBMapper mapper = new DynamoDBMapper(dynamoDbClient, dynamoDBMapperConfig);

        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);
        bind(AmazonDynamoDB.class).toInstance(dynamoDbClient);
        bind(DynamoDB.class).toInstance(new DynamoDB(dynamoDbClient));
        bind(DynamoDBMapper.class).toInstance(mapper);
        bind(AmazonDynamoDBLockClient.class).toInstance(dynamoDBLockClient);

    }
}
