package com.inttra.mercury.cfast.dashboards.config;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.codahale.metrics.MetricRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.inttra.mercury.cfast.dashboards.health.ConsoleStatusLogger;
import io.dropwizard.setup.Environment;

import java.time.Clock;

public class CfastDashboardsApplicationModule extends AbstractModule {

    private final CfastDashboardsConfig config;
    private final Environment environment;


    public CfastDashboardsApplicationModule(CfastDashboardsConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(Environment.class).toInstance(environment);
        bind(MetricRegistry.class).toInstance(environment.metrics());
        bind(ObjectMapper.class).toInstance(environment.getObjectMapper());

        final AmazonDynamoDB dynamoDbClient = AmazonDynamoDBClientBuilder.standard()
                .withRegion(Regions.US_EAST_1)
                .withCredentials(new DefaultAWSCredentialsProviderChain())
                .build();
        
        install(new DynamoDbModule(dynamoDbClient, config, environment));
        install(new CustomerDashboardStoreModule());
        install(new CarrierDashboardStoreModule());
        install(new StreamWorkersModule(environment));
        install(new CloudWatchMetricsModule());

        bind(Clock.class).toInstance(Clock.systemUTC());

        environment.lifecycle().manage(new ConsoleStatusLogger(environment.metrics()));
    }
}
