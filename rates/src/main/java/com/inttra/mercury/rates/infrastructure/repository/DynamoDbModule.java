package com.inttra.mercury.rates.infrastructure.repository;


import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.infrastructure.RateRepository;
import com.inttra.mercury.rates.infrastructure.dropwizard.RatesApplicationConfig;
import io.dropwizard.setup.Environment;

public class DynamoDbModule extends AbstractModule {
    private final RatesApplicationConfig config;

    public DynamoDbModule(RatesApplicationConfig config, Environment environment){
        this.config = config;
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

        bind(RateRepository.class).to(RateDao.class);
    }
}
