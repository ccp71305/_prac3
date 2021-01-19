package com.inttra.mercury.messaging.config;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.messaging.sqs.SQSReader;
import com.inttra.mercury.messaging.sqs.SQSWriter;
import io.dropwizard.setup.Environment;

public class SQSModule extends AbstractModule {

    private final Environment environment;

    public SQSModule(Environment environment) {
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(AmazonSQS.class).annotatedWith(Names.named(SQSReader.READER_NAME))
                .toInstance(AmazonSQSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sqs_reader).build());
        bind(AmazonSQS.class).annotatedWith(Names.named(SQSWriter.WRITER_NAME))
                .toInstance(AmazonSQSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sqs_writer).build());

    }
}