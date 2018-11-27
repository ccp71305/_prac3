package com.inttra.mercury.cfast.batch.infrastructure.modules;

import com.codahale.metrics.MetricRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.atlantida.bbtests.TestingPurposeConfig;
import com.inttra.atlantida.dynamodb.SimpleDynamoDbConfig;
import com.inttra.mercury.cfast.batch.infrastructure.configs.AppianWayConfig;
import com.inttra.mercury.cfast.batch.infrastructure.configs.CachingConfig;
import com.inttra.mercury.cfast.batch.infrastructure.configs.CachingConfigsProvider;
import com.inttra.mercury.cfast.batch.infrastructure.configs.CfastBatchApplicationConfig;
import com.inttra.mercury.cfast.batch.infrastructure.configs.PodConfiguration;
import io.dropwizard.setup.Environment;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

public final class CfastBatchBootstrapModule extends AbstractModule {
    private final CfastBatchApplicationConfig config;
    private final Environment environment;

    public CfastBatchBootstrapModule(CfastBatchApplicationConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bindConfigurationOptions();
        bind(Clock.class).toInstance(initClock());

        // configurable commands does not have environment
        if (environment != null) {
            bind(Environment.class).toInstance(environment);
            bind(ObjectMapper.class).toInstance(environment.getObjectMapper());
            bind(MetricRegistry.class).toInstance(environment.metrics());
        }
    }

    private void bindConfigurationOptions() {
        bind(CfastBatchApplicationConfig.class).toInstance(config);
        bind(CachingConfigsProvider.class).toInstance(config);
        bind(SimpleDynamoDbConfig.class).toInstance(config.getDynamoDbOptions());
        bind(PodConfiguration.class).toInstance(config.getPodConfiguration());
        bind(AppianWayConfig.class).toInstance(config.getAppianWayConfig());
        config.getCachingConfigs().forEach(cachingConfig ->
                bind(CachingConfig.class).annotatedWith(Names.named(cachingConfig.getName())).toInstance(cachingConfig)
        );
    }

    private Clock initClock() {
        TestingPurposeConfig testingPurposeConfig = config.getTestingPurposeConfig();
        if (testingPurposeConfig != null && isNotBlank(testingPurposeConfig.getClockTime())) {
            return Clock.fixed(Instant.parse(testingPurposeConfig.getClockTime()), ZoneOffset.UTC);
        } else {
            return Clock.systemUTC();
        }
    }
}
