package com.inttra.mercury.oceanschedules.process.loader.module;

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
import com.inttra.mercury.module.JestModule;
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
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.tasks.OceanScheduleLoaderTask;
import java.time.Clock;

/**
 * Manage binding for injection
 */
public class OceanSchedulesLoaderModule extends AbstractModule {

    private final OceanSchedulesLoaderConfig configuration;

    public OceanSchedulesLoaderModule(OceanSchedulesLoaderConfig config) {
        this.configuration = config;
    }

    @Override
    protected void configure() {
        ClientConfiguration noRetriesConfig = new ClientConfiguration().withMaxErrorRetry(0);

        install(new JestModule(configuration.getEsConfig()));

        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.standard().withClientConfiguration(
                noRetriesConfig).build());
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.standard().withClientConfiguration(
                noRetriesConfig).build());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(
                noRetriesConfig).build());

        bind(OceanSchedulesLoaderConfig.class).toInstance(configuration);
        bind(MessageSender.class).to(SQSClient.class);
        bind(EventHandlerConfig.class).toInstance(configuration.getEventHandlerConfig());
        bind(ExceptionEventHandler.class).to(QueueExceptionEventHandler.class);
        bind(Listener.class).to(SQSListener.class);
        bind(Clock.class).toInstance(Clock.systemUTC());

        install(new ExternalWrapperModule());
    }

    @Provides
    @Singleton
    EventPublisher snsEventPublisher(final AmazonSNS amazonSNS) {
        return new SNSEventPublisher(configuration.getAwsConfig().getSnsTopicArn(), new SNSClient(amazonSNS));
    }

    @Provides
    @Singleton
    public SQSListener sqsListener(final SQSClient sqsClient,
            final OceanScheduleLoaderTask processorTask) {
        return new SQSListener(
                sqsClient,
                configuration.getAwsConfig().getWaitTimeSeconds(),
                configuration.getAwsConfig().getMaxNumberOfMessages(),
                configuration.getAwsConfig().getInQueueUrl(),
                processorTask::process,
                configuration.getAwsConfig().getExitOnEmptyQueue());
    }

}
