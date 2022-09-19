package com.inttra.mercury.oceanschedules.collector.config;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.client.external.OceanSchedulesMapper;
import com.inttra.mercury.oceanschedules.collector.client.external.maersk.MaerskClient;
import com.inttra.mercury.oceanschedules.collector.service.ScheduleCollectorProcessor;
import com.inttra.mercury.oceanschedules.process.common.config.AWSClientConfiguration;
import com.inttra.mercury.oceanschedules.process.common.listener.SqsThreadPoolListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import io.dropwizard.setup.Environment;

public class OceanSchedulesCollectorModule extends AbstractModule {
    public static final String SCHEDULE_COLLECTOR_HANDLER_NAME = "scheduleCollectorHandler";
    private final OceanSchedulesCollectorConfig configuration;
    private final Environment environment;

    public OceanSchedulesCollectorModule(OceanSchedulesCollectorConfig configuration, Environment environment) {
        this.configuration = configuration;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(OceanSchedulesCollectorConfig.class).toInstance(configuration);
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sqs_listener).build());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sns_publish).build());
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.s3_read_put_copy).build());

        if (configuration.getServiceDefinitions() != null) {
            configuration.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }

        if (configuration.getExternalServiceDefinitions() != null) {
            this.configuration.getExternalServiceDefinitions().
                    forEach(externalServiceDefinition -> {
                        bind(ExternalServiceDefinition.class)
                                .annotatedWith(Names.named(externalServiceDefinition.getName()))
                                .toInstance(externalServiceDefinition);
                    });
        }

        Multibinder<OceanSchedulesMapper> externalClientBinder = Multibinder.newSetBinder(binder(), OceanSchedulesMapper.class);
        externalClientBinder.addBinding().to(MaerskClient.class);

    }
    @Provides
    @Named("scheduleCollectorHandler")
    static SqsThreadPoolListener getScheduleCollectorHandler(SQSClient sqsClient,
                                                             OceanSchedulesCollectorConfig configuration,
                                                             ScheduleCollectorProcessor processor) {
        return new SqsThreadPoolListener(sqsClient,
                configuration.getScheduleCollectorConfig().getInboundPortPairSqs(),
                configuration.getScheduleCollectorConfig().getInboundPortPairThreadPoolConfig(),
                processor::process);
    }

}
