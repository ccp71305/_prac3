package com.inttra.mercury.reportbridge.config;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import io.dropwizard.setup.Environment;

public class ReportBridgeApplicationInjector extends AbstractModule {

    private Environment environment;
    private ReportBridgeConfig reportBridgeConfig;

    public ReportBridgeApplicationInjector(ReportBridgeConfig reportBridgeConfig, Environment environment) {
        this.reportBridgeConfig = reportBridgeConfig;
        this.environment = environment;
    }

    public static ReportBridgeApplicationInjector newInstance(ReportBridgeConfig reportBridgeConfig, Environment environment) {
        return new ReportBridgeApplicationInjector(reportBridgeConfig, environment);
    }

    @Override
    protected void configure() {
        if (reportBridgeConfig.getServiceDefinitions() != null) {
            reportBridgeConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }

        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.defaultClient());
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.defaultClient());
    }

}
