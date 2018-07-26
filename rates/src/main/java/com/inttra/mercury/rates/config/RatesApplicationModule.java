package com.inttra.mercury.rates.config;


import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.google.inject.AbstractModule;
import io.dropwizard.setup.Environment;

public class RatesApplicationModule extends AbstractModule {

    private final RatesApplicationConfig config;
    private final Environment environment;

    public RatesApplicationModule(RatesApplicationConfig config, Environment environment){
        this.config = config;
        this.environment = environment;
    }


    @Override
    protected void configure() {

        final AmazonDynamoDB dynamoDbClient = AmazonDynamoDBClientBuilder.standard().build();

        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";

        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig(dynamoDbClient, prefix);

        DynamoDBMapper mapper = dynamoDbConfig.createMapper();
        bind(AmazonDynamoDB.class).toInstance(dynamoDbClient);
        bind(DynamoDB.class).toInstance(new DynamoDB(dynamoDbClient));
        bind(DynamoDbConfig.class).toInstance(dynamoDbConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);
    }
}
