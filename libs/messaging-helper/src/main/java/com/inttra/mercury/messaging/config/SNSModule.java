package com.inttra.mercury.messaging.config;

import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.messaging.sqs.SQSReader;
import io.dropwizard.setup.Environment;

public class SNSModule extends AbstractModule {

    private final Environment environment;

    public SNSModule(Environment environment) {
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(AmazonSNS.class).annotatedWith(Names.named(SQSReader.READER_NAME))
                .toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sns_publish).build());
    }
}