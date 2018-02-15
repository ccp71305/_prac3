package com.inttra.mercury.oceanschedules.process.outbound;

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
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.MessageSender;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import io.dropwizard.setup.Environment;

/**
 *
 */
public class OceanSchedulesOutboundProcessInjector extends AbstractModule {

    private final OceanSchedulesOutboundProcessorConfiguration configuration;
    private final Environment environment;

    public OceanSchedulesOutboundProcessInjector(OceanSchedulesOutboundProcessorConfiguration config,
            Environment environment) {
        this.configuration = config;
        this.environment = environment;
    }

    public static OceanSchedulesOutboundProcessInjector generator(
            OceanSchedulesOutboundProcessorConfiguration config,
            Environment environment) {
        return new OceanSchedulesOutboundProcessInjector(config, environment);
    }

    @Override
    protected void configure() {
        ClientConfiguration noRetriesConfig = new ClientConfiguration().withMaxErrorRetry(0);

        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(
                noRetriesConfig).build());
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.standard().withClientConfiguration(
                noRetriesConfig).build());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(
                noRetriesConfig).build());

        bind(ScheduleProcessorTask.class).toInstance(new ScheduleProcessorTask());
        bind(MessageSender.class).to(SQSClient.class);
        bind(Listener.class).to(SQSListener.class);
    }

    @Provides
    @Singleton
    public SQSListener sqsListener(final SQSClient sqsClient,
            final ScheduleProcessorTask processorTask) {
        return new SQSListener(
                sqsClient,
                configuration.getWaitTimeSeconds(),
                configuration.getMaxNumberOfMessages(),
                configuration.getInQueueUrl(),
                processorTask::process
        );
    }
}
