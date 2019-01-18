package com.inttra.mercury.cfast.batch.infrastructure.modules;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.codahale.metrics.MetricRegistry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import com.google.inject.util.Providers;
import com.inttra.atlantida.appianway.event.EventPublisher;
import com.inttra.atlantida.appianway.event.LoggingDummyEventPublisher;
import com.inttra.atlantida.bbtests.TestingPurposeConfig;
import com.inttra.atlantida.filestorage.S3ClientModule;
import com.inttra.atlantida.id.CompactIntegerIdFactory;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.atlantida.persistence.DynamoClientModule;
import com.inttra.atlantida.persistence.DynamoDbConfig;
import com.inttra.atlantida.queue.SQSClientModule;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cfast.batch.infrastructure.SNSEventPublisher;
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
        bind(IdFactory.class).to(getIdFactory()).in(Singleton.class);

        // configurable commands does not have environment
        if (environment != null) {
            bind(Environment.class).toInstance(environment);
            bind(ObjectMapper.class).toInstance(environment.getObjectMapper());
            bind(MetricRegistry.class).toInstance(environment.metrics());
        }

        TestingPurposeConfig testingPurposeConfig = config.getTestingPurposeConfig();
        install(new S3ClientModule(testingPurposeConfig != null ? testingPurposeConfig.getS3AWSEndpoint() : null));
        install(new SQSClientModule(testingPurposeConfig != null ? testingPurposeConfig.getSqsAWSEndpoint() : null));
        install(new DynamoClientModule(config.getDynamoDbOptions(),
                testingPurposeConfig != null ? testingPurposeConfig.getDynamoAWSEndpoint() : null));

        if (testingPurposeConfig != null && testingPurposeConfig.getSnsLogToFile() != null) {
            bind(EventPublisher.class)
                    .toInstance(new LoggingDummyEventPublisher(testingPurposeConfig.getSnsLogToFile()));
        } else {
            bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.defaultClient());
            bind(EventPublisher.class).to(SNSEventPublisher.class);
        }
    }

    private void bindConfigurationOptions() {
        bind(CfastBatchApplicationConfig.class).toInstance(config);
        bind(CachingConfigsProvider.class).toInstance(config);
        bind(DynamoDbConfig.class).toInstance(config.getDynamoDbOptions());
        bind(PodConfiguration.class).toInstance(config.getPodConfiguration());
        bind(AppianWayConfig.class).toInstance(config.getAppianWayConfig());
        bind(TestingPurposeConfig.class).toProvider((Providers.of(config.getTestingPurposeConfig())));
        config.getCachingConfigs().forEach(cachingConfig ->
                bind(CachingConfig.class).annotatedWith(Names.named(cachingConfig.getName())).toInstance(cachingConfig)
        );
    }

    @Provides
    @Singleton
    com.inttra.mercury.cam.config.DynamoDbConfig bindConfigForCamCompatibility(AmazonDynamoDB client, DynamoDbConfig dynamoDbConfig) {
        return new com.inttra.mercury.cam.config.DynamoDbConfig(client, dynamoDbConfig.getTablesPrefix());
    }

    @Provides
    @Singleton
    DynamoDBTableMapper<Forecast, String, ?> createDynamoTableMapperForecasts(DynamoDBMapper mapper) {
        return mapper.newTableMapper(Forecast.class);
    }

    @Provides
    @Singleton
    DynamoDBTableMapper<Supply, String, ?> createDynamoTableMapperSupplies(DynamoDBMapper mapper) {
        return mapper.newTableMapper(Supply.class);
    }

    private Class<? extends IdFactory> getIdFactory() {
        TestingPurposeConfig testingPurposeConfig = config.getTestingPurposeConfig();
        if (testingPurposeConfig != null && testingPurposeConfig.isUseIntegerIdGenerator()) {
            return CompactIntegerIdFactory.class;
        }
        return RandomIdFactory.class;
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
