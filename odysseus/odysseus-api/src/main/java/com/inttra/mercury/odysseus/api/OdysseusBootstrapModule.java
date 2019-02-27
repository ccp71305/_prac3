package com.inttra.mercury.odysseus.api;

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
import io.dropwizard.setup.Environment;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

public class OdysseusBootstrapModule extends AbstractModule {
    private final OdysseusApplicationConfig config;
    private final Environment environment;

    OdysseusBootstrapModule(OdysseusApplicationConfig config, Environment environment) {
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
        install(new S3ClientModule(testingPurposeConfig != null ? testingPurposeConfig.getS3AWSEndpoint() : null));

        if (environment != null) {
            bind(Environment.class).toInstance(environment);
            bind(ObjectMapper.class).toInstance(environment.getObjectMapper());
            bind(MetricRegistry.class).toInstance(environment.metrics());
        }
    }

    private void bindConfigurationOptions() {
        bind(OdysseusApplicationConfig.class).toInstance(config);
        bind(CachingConfigsProvider.class).toInstance(config);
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
