package com.inttra.mercury.rates.batch.infrastructure.dropwizard;

import com.codahale.metrics.MetricRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import com.inttra.atlantida.bbtests.TestingPurposeConfig;
import com.inttra.atlantida.filestorage.S3ClientModule;
import com.inttra.atlantida.id.CompactIntegerIdFactory;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.atlantida.network.CachingConfigsProvider;
import com.inttra.atlantida.network.NetworkServicesModule;
import com.inttra.atlantida.network.upload.UploadModule;
import com.inttra.atlantida.persistence.DynamoClientModule;
import com.inttra.atlantida.persistence.DynamoDbConfig;
import com.inttra.atlantida.queue.SQSClientModule;
import com.inttra.mercury.rates.batch.infrastructure.appianway.RatesAppianWayConfig;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.RatesFileStorageConfig;
import com.inttra.mercury.rates.commons.application.aliasing.config.CompanyNameToIdConfig;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration;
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
        bind(IdFactory.class).to(getIdFactory()).in(Singleton.class);

        install(new NetworkServicesModule(config.getNetworkServiceConfig(),
                config.getAuthServiceConfig(),
                config.getCachingConfigs()));

        TestingPurposeConfig testingPurposeConfig = config.getTestingPurposeConfig();
        install(new SQSClientModule(testingPurposeConfig != null ? testingPurposeConfig.getSqsAWSEndpoint() : null));
        install(new DynamoClientModule(config.getDynamoDbOptions(),
                testingPurposeConfig != null ? testingPurposeConfig.getDynamoAWSEndpoint() : null));
        install(new S3ClientModule(testingPurposeConfig != null ? testingPurposeConfig.getS3AWSEndpoint() : null));
        install(new UploadModule(config.getUploadServiceConfig()));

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
        bind(DynamoDbConfig.class).toInstance(config.getDynamoDbOptions());
        bind(PodConfiguration.class).toInstance(config.getPodConfiguration());
        bind(CompanyNameToIdConfig.class)
                .annotatedWith(CarrierBindings.MaerskSpecific.class)
                .toInstance(config.getMaerskCompanyNameToIdConfig());
        bind(CompanyNameToIdConfig.class)
                .annotatedWith(CarrierBindings.EvergreenSpecific.class)
                .toInstance(config.getEvergreenCompanyNameToIdConfig());
        bind(RatesFileStorageConfig.class).toInstance(config.getFileStorageConfig());
        bind(RatesAppianWayConfig.class).toInstance(config.getAppianWayConfig());
    }

    private Clock initClock() {
        TestingPurposeConfig testingPurposeConfig = config.getTestingPurposeConfig();
        if (testingPurposeConfig != null && isNotBlank(testingPurposeConfig.getClockTime())) {
            return Clock.fixed(Instant.parse(testingPurposeConfig.getClockTime()), ZoneOffset.UTC);
        } else {
            return Clock.systemUTC();
        }
    }

    private Class<? extends IdFactory> getIdFactory() {
        TestingPurposeConfig testingPurposeConfig = config.getTestingPurposeConfig();
        if (testingPurposeConfig != null && testingPurposeConfig.isUseIntegerIdGenerator()) {
            return CompactIntegerIdFactory.class;
        }
        return RandomIdFactory.class;
    }
}
