package com.inttra.mercury.oceanschedules.portpair.generator.config;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.portpair.generator.service.ScheduleGeneratorProcessor;
import com.inttra.mercury.oceanschedules.process.common.config.AWSClientConfiguration;
import com.inttra.mercury.oceanschedules.process.common.listener.SqsThreadPoolListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import io.dropwizard.setup.Environment;

public class OceanSchedulesPortPairGeneratorModule extends AbstractModule {
    private final OceanSchedulesPortPairGeneratorConfig configuration;
    private final Environment environment;

    public OceanSchedulesPortPairGeneratorModule(OceanSchedulesPortPairGeneratorConfig configuration, Environment environment) {
        this.configuration = configuration;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(OceanSchedulesPortPairGeneratorConfig.class).toInstance(configuration);
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sqs_listener).build());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sns_publish).build());
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.s3_read_put_copy).build());

        if (configuration.getServiceDefinitions() != null) {
            configuration.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
    }

    @Provides
    @Named("portPairGeneratorHandler")
    static SqsThreadPoolListener getSchedulePortPairHandler(SQSClient sqsClient,
                                                            OceanSchedulesPortPairGeneratorConfig configuration,
                                                            ScheduleGeneratorProcessor processor) {
        return new SqsThreadPoolListener(sqsClient,
                configuration.getPortPairGeneratorConfig().getInboundPortPairSqs(),
                configuration.getPortPairGeneratorConfig().getInboundPortPairThreadPoolConfig(),
                processor::process);
    }

}
