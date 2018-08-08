package com.inttra.mercury.oceanschedules.process.outbound.module;

import com.amazonaws.ClientConfiguration;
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
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.MessageSender;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.outbound.ScheduleProcessorTask;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.listener.OutboundSQSListener;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;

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

        ClientConfiguration noRetriesConfig = new ClientConfiguration().withMaxErrorRetry(0);

        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(noRetriesConfig).build());
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.standard().withClientConfiguration(noRetriesConfig).build());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(noRetriesConfig).build());

        bind(MessageSender.class).to(SQSClient.class);
        bind(Listener.class).to(OutboundSQSListener.class);

        this.oceanSchedulesOutboundProcessorConfiguration.getServiceDefinitions().forEach(serviceDefinition -> {
            bind(ServiceDefinition.class)
                    .annotatedWith(Names.named(serviceDefinition.getName()))
                    .toInstance(serviceDefinition);
        });

    }

    @Provides
    @Singleton
    public OutboundSQSListener getSqsListener(final SQSClient sqsClient,
            final ScheduleProcessorTask processorTask) {
        return new OutboundSQSListener(
                sqsClient,
                oceanSchedulesOutboundProcessorConfiguration.getWaitTimeSeconds(),
                oceanSchedulesOutboundProcessorConfiguration.getMaxNumberOfMessages(),
                oceanSchedulesOutboundProcessorConfiguration.getInQueueUrl(),
                processorTask::process,
                oceanSchedulesOutboundProcessorConfiguration.getExitOnEmptyQueue());
    }

}
