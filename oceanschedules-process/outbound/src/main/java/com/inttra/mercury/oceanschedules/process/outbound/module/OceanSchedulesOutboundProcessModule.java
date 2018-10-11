package com.inttra.mercury.oceanschedules.process.outbound.module;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.config.AWSClientConfiguration;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.QueueExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventPublisher;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.SNSEventPublisher;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.ExternalWrapperModule;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.MessageSender;
import com.inttra.mercury.oceanschedules.process.common.messaging.SNSClient;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.outbound.OutboundProcessorTask;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import java.time.Clock;

public class OceanSchedulesOutboundProcessModule extends AbstractModule {

    private final OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;

    public OceanSchedulesOutboundProcessModule(OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration) {
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
    }

    @Override
    protected void configure() {

        bind(OceanSchedulesOutboundProcessorConfiguration.class).toInstance(oceanSchedulesOutboundProcessorConfiguration);
        Client client = ClientBuilder.newClient();
        bind(Client.class).toInstance(client);

        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sqs_listener).build());
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.s3_read_put_copy).build());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(AWSClientConfiguration.sns_publish).build());

        bind(EventHandlerConfig.class).toInstance(oceanSchedulesOutboundProcessorConfiguration.getEventHandlerConfig());
        bind(ExceptionEventHandler.class).to(QueueExceptionEventHandler.class);
        bind(MessageSender.class).to(SQSClient.class);
        bind(Listener.class).to(SQSListener.class);
        bind(Clock.class).toInstance(Clock.systemUTC());

        install(new ExternalWrapperModule());

        this.oceanSchedulesOutboundProcessorConfiguration.getServiceDefinitions().forEach(serviceDefinition -> {
            bind(ServiceDefinition.class)
                    .annotatedWith(Names.named(serviceDefinition.getName()))
                    .toInstance(serviceDefinition);
        });

    }

    @Provides
    @Singleton
    EventPublisher snsEventPublisher(final AmazonSNS amazonSNS) {
        return new SNSEventPublisher(oceanSchedulesOutboundProcessorConfiguration.getSnsTopicArn(), new SNSClient(amazonSNS));
    }

    @Provides
    @Singleton
    public SQSListener getSqsListener(final SQSClient sqsClient,
            final OutboundProcessorTask processorTask) {
        return new SQSListener(
                sqsClient,
                oceanSchedulesOutboundProcessorConfiguration.getWaitTimeSeconds(),
                oceanSchedulesOutboundProcessorConfiguration.getMaxNumberOfMessages(),
                oceanSchedulesOutboundProcessorConfiguration.getInQueueUrl(),
                processorTask::process,
                oceanSchedulesOutboundProcessorConfiguration.getExitOnEmptyQueue());
    }

}
