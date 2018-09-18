package com.inttra.mercury.rates.batch.infrastructure.appianway;

import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.TestingPurposeConfig;

public class AppianWayIntegrationModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.defaultClient());
    }

    @Provides
    @Singleton
    EventPublisher createEventPublisher(RatesBatchApplicationConfig config,
                                        RatesAppianWayConfig appianWayConfig,
                                        ObjectMapper objectMapper,
                                        AmazonSNS amazonSNS) {
        TestingPurposeConfig testingPurposeConfig = config.getTestingPurposeConfig();
        if (testingPurposeConfig != null && testingPurposeConfig.isUseDummySns()) {
            return new DummyEventPublisher();
        } else {
            return new SNSEventPublisher(appianWayConfig, objectMapper, amazonSNS);
        }
    }
}
