package com.inttra.mercury.rates.batch.infrastructure.dropwizard;

import com.codahale.metrics.MetricRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.rates.batch.infrastructure.appianway.RatesAppianWayConfig;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageConfig;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory;
import com.inttra.mercury.rates.commons.infrastructure.aliases.CompanyNameToIdConfig;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfigsProvider;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.TestingPurposeConfig;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions;
import com.inttra.mercury.rates.commons.infrastructure.utils.CompactIntegerIdFactory;
import com.inttra.mercury.rates.commons.infrastructure.utils.RandomUniqueIdFactory;
import com.palominolabs.metrics.guice.MetricsInstrumentationModule;
import io.dropwizard.setup.Environment;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

public final class RatesBatchBootstrapModule extends AbstractModule {
    private final RatesBatchApplicationConfig config;
    private final Environment environment;

    public RatesBatchBootstrapModule(RatesBatchApplicationConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bindConfigurationOptions();
        bind(Clock.class).toInstance(initClock());
        bind(UniqueIdFactory.class).to(getIdFactory());

        // configurable commands does not have environment
        if (environment != null) {
            bind(Environment.class).toInstance(environment);
            bind(ObjectMapper.class).toInstance(environment.getObjectMapper());
            bind(MetricRegistry.class).toInstance(environment.metrics());

            install(MetricsInstrumentationModule.builder()
                    .withMetricRegistry(environment.metrics())
                    .build());
        }
    }

    private void bindConfigurationOptions() {
        bind(RatesBatchApplicationConfig.class).toInstance(config);
        bind(CachingConfigsProvider.class).toInstance(config);
        bind(DynamoDbOptions.class).toInstance(config.getDynamoDbOptions());
        bind(PodConfiguration.class).toInstance(config.getPodConfiguration());
        bind(CompanyNameToIdConfig.class).annotatedWith(CarrierBindings.MaerskSpecific.class).toInstance(config.getCompanyNameToIdConfig());
        bind(FileStorageConfig.class).toInstance(config.getFileStorageConfig());
        bind(RatesAppianWayConfig.class).toInstance(config.getAppianWayConfig());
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

    private Class<? extends UniqueIdFactory> getIdFactory() {
        TestingPurposeConfig testingPurposeConfig = config.getTestingPurposeConfig();
        if (testingPurposeConfig != null && testingPurposeConfig.isUseIntegerIdGenerator()) {
            return CompactIntegerIdFactory.class;
        }
        return RandomUniqueIdFactory.class;
    }
}
