package com.inttra.mercury.reportbridge.config;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.reportbridge.booking.BookingFeedProcessorTask;
import com.inttra.mercury.reportbridge.common.FeedProcessorTask;
import io.dropwizard.setup.Environment;

public class ReportBridgeApplicationInjector extends AbstractModule {

    private Environment environment;
    private ReportBridgeConfig reportBridgeConfig;

    public ReportBridgeApplicationInjector(ReportBridgeConfig reportBridgeConfig, Environment environment) {
        this.reportBridgeConfig = reportBridgeConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {

        if (reportBridgeConfig.getServiceDefinitions() != null) {
            reportBridgeConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }

        if(reportBridgeConfig.getSqsConfigurations() != null) {
            reportBridgeConfig.getSqsConfigurations()
                    .forEach(sqsConfig -> bind(SQSConfiguration.class)
                            .annotatedWith(Names.named(sqsConfig.getName()))
                            .toInstance(sqsConfig));
        }

        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.defaultClient());
        bind(FeedProcessorTask.class).annotatedWith(Names.named(BookingFeedProcessorTask.FEEDPROCESSOR_NAME)).to(BookingFeedProcessorTask.class);
    }

}
