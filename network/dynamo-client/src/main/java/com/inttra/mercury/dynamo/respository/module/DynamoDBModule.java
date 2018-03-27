package com.inttra.mercury.dynamo.respository.module;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.util.StringUtils;
import com.google.inject.AbstractModule;
import io.dropwizard.setup.Environment;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

public class DynamoDBModule extends AbstractModule {

    private final DynamoDbConfig config;
    private final Environment environment;

    public DynamoDBModule(DynamoDbConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;

        if (StringUtils.isNullOrEmpty(config.getEnvironment())) {
            throw new IllegalArgumentException("Dynamo prefix can not be null or empty");
        }
    }

    @Override
    protected void configure() {
        final AmazonDynamoDB dynamoDbClient = AmazonDynamoDBClientBuilder.standard().build();
        final String prefix = config.getEnvironment() + "_";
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
