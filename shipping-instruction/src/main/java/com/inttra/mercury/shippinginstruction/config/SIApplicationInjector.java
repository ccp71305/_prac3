package com.inttra.mercury.shippinginstruction.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.shippinginstruction.dao.DynamoSupport;
import io.dropwizard.jdbi.DBIFactory;
import io.dropwizard.setup.Environment;
import org.skife.jdbi.v2.DBI;

import java.time.Clock;

public class SIApplicationInjector extends AbstractModule {

    private SIApplicationConfig siApplicationConfig;

    private Environment environment;

    SIApplicationInjector(SIApplicationConfig siPIApplicationConfig, Environment environment) {
        this.siApplicationConfig = siPIApplicationConfig;
        this.environment = environment;
    }

    public static SIApplicationInjector generator(SIApplicationConfig bc, Environment environment) {
        return new SIApplicationInjector(bc, environment);
    }

    @Override
    public void configure() {
        final DBIFactory factory = new DBIFactory();
        try {
            DBI jdbi = factory.build(environment, siApplicationConfig.getDataSourceFactory(), "oracle");
            bind(DBI.class).toInstance(jdbi);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        AmazonDynamoDB client = DynamoSupport.newClient(siApplicationConfig.getDynamoDbConfig());
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoSupport.newDynamoDBMapperConfig(siApplicationConfig.getDynamoDbConfig());
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, siApplicationConfig.getDynamoDbConfig(), dynamoDBMapperConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);


        if (siApplicationConfig.getServiceDefinitions() != null) {
            siApplicationConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
        bind(Clock.class).toInstance(Clock.systemUTC());
        install(new JestModule(siApplicationConfig.getSiElasticSearch()));
    }
}
