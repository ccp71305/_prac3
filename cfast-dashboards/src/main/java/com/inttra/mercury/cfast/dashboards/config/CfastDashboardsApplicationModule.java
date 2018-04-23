package com.inttra.mercury.cfast.dashboards.config;

import com.codahale.metrics.MetricRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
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
        install(new DynamoDbModule(config, environment));
        install(new CustomerDashboardStoreModule());
        install(new CarrierDashboardStoreModule());
        install(new StreamWorkersModule(environment));
        install(new CloudWatchMetricsModule());

        bind(Clock.class).toInstance(Clock.systemUTC());
    }
}
