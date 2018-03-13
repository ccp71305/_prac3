package com.inttra.mercury.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.google.inject.AbstractModule;
import com.inttra.mercury.NetworkServicesConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.setup.Environment;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

public class DynamoDBModule extends AbstractModule {

    private final NetworkServicesConfig config;
    private final Environment environment;

    public DynamoDBModule(NetworkServicesConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {

        final AmazonDynamoDB dynamoDbClient = AmazonDynamoDBClientBuilder.standard().build();
        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";
        final DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
            .withTableNameOverride(withTableNamePrefix(prefix))
            .build();
        final DynamoDBMapper mapper = new DynamoDBMapper(dynamoDbClient, dynamoDBMapperConfig);

        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);
        bind(AmazonDynamoDB.class).toInstance(dynamoDbClient);
        bind(DynamoDB.class).toInstance(new DynamoDB(dynamoDbClient));
        bind(DynamoDBMapper.class).toInstance(mapper);

    }
}
