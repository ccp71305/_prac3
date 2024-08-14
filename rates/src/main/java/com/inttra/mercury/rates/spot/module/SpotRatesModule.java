package com.inttra.mercury.rates.spot.module;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.rates.config.ExternalServiceDefinition;
import com.inttra.mercury.rates.config.RatesConfig;
import com.inttra.mercury.rates.spot.dynamodb.DynamoSupport;
import io.dropwizard.core.setup.Environment;


public class SpotRatesModule extends AbstractModule {
    private final RatesConfig ratesConfig;
    private final Environment environment;

    public SpotRatesModule(RatesConfig ratesConfig, Environment environment) {
        this.ratesConfig = ratesConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        DynamoDbConfig dynamoDbConfig = ratesConfig.getSpotRateConfig().getDynamoDbConfig();

        AmazonDynamoDB amazonDynamoDBClient = DynamoSupport.newClient(dynamoDbConfig);
        bind(AmazonDynamoDB.class).toInstance(amazonDynamoDBClient);

        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoSupport.newDynamoDBMapperConfig(dynamoDbConfig);
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        DynamoDBMapper mapper = DynamoSupport.newMapper(amazonDynamoDBClient, dynamoDbConfig, dynamoDBMapperConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);

        if (this.ratesConfig.getSpotRateConfig() != null &&
                this.ratesConfig.getSpotRateConfig().getServices() != null) {
            this.ratesConfig.getSpotRateConfig().getServices().
                    forEach(serviceDefinition ->{
                        bind(ExternalServiceDefinition.class)
                                .annotatedWith(Names.named(serviceDefinition.getName()))
                                .toInstance(serviceDefinition);
                    });
        }
    }
}

