package com.inttra.mercury.rates.infrastructure.dropwizard;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import io.dropwizard.setup.Environment;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

public final class RatesBootstrapModule extends AbstractModule {
    private final RatesApplicationConfig config;
    private final Environment environment;

    public RatesBootstrapModule(RatesApplicationConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(RatesApplicationConfig.class).toInstance(config);
        bind(DynamoDbOptions.class).toInstance(config.getDynamoDbOptions());
        bind(Clock.class).toInstance(initClock());

        // configurable commands does not have environment
        if (environment != null) {
            bind(Environment.class).toInstance(environment);
            bind(ObjectMapper.class).toInstance(environment.getObjectMapper());
        }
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
