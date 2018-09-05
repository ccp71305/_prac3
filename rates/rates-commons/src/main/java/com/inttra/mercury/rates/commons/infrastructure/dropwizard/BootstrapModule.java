package com.inttra.mercury.rates.commons.infrastructure.dropwizard;

import com.google.inject.AbstractModule;
import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions;
import com.inttra.mercury.rates.commons.infrastructure.utils.CompactIntegerIdFactory;
import com.inttra.mercury.rates.commons.infrastructure.utils.RandomUniqueIdFactory;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

public class BootstrapModule extends AbstractModule {
    private final DynamoDbOptions dynamoDbOptions;
    private final TestingPurposeConfig testingPurposeConfig;

    public BootstrapModule(DynamoDbOptions dynamoDbOptions, TestingPurposeConfig testingPurposeConfig) {
        this.dynamoDbOptions = dynamoDbOptions;
        this.testingPurposeConfig = testingPurposeConfig;
    }

    @Override
    protected void configure() {
        bind(DynamoDbOptions.class).toInstance(dynamoDbOptions);
        bind(Clock.class).toInstance(initClock());
        bind(UniqueIdFactory.class).to(getIdFactory());
    }

    private Clock initClock() {
        if (testingPurposeConfig != null && isNotBlank(testingPurposeConfig.getClockTime())) {
            return Clock.fixed(Instant.parse(testingPurposeConfig.getClockTime()), ZoneOffset.UTC);
        } else {
            return Clock.systemUTC();
        }
    }

    private Class<? extends UniqueIdFactory> getIdFactory() {
        if (testingPurposeConfig != null && testingPurposeConfig.isUseIntegerIdGenerator()) {
            return CompactIntegerIdFactory.class;
        }
        return RandomUniqueIdFactory.class;
    }
}
