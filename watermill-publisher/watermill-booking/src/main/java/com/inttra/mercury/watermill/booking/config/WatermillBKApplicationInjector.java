package com.inttra.mercury.watermill.booking.config;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.e2open.watermill.proto.api.PublisherGrpc;
import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.logging.SNSEventPublisher;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.watermill.booking.task.WatermillBKTask;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import com.inttra.mercury.watermill.commons.s3.S3WorkspaceService;
import com.inttra.mercury.watermill.commons.s3.WorkspaceService;
import com.inttra.mercury.watermill.commons.sqs.DeadLetterService;
import com.inttra.mercury.watermill.commons.sqs.ListenerManager;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import com.inttra.mercury.watermill.commons.sqs.SQSListener;
import com.inttra.mercury.watermill.commons.sqs.SQSListenerClient;
import com.inttra.mercury.watermill.commons.threaddispatcher.AsyncDispatcher;
import io.dropwizard.setup.Environment;
import io.grpc.ManagedChannel;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Slf4j
public class WatermillBKApplicationInjector extends AbstractModule {
    private final WatermillBookingConfig config;
    private final Environment environment;

    WatermillBKApplicationInjector(WatermillBookingConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    public static WatermillBKApplicationInjector generator(WatermillBookingConfig bc, Environment environment) {
        return new WatermillBKApplicationInjector(bc, environment);
    }

    @Provides
    @Singleton
    ListenerManager listenerManager(final List<SQSListener> sqsListeners, DeadLetterService dlqService) {
        return new ListenerManager(sqsListeners, dlqService);
    }

    @Provides
    @Singleton
    List<SQSListener> getSQSListener(final Provider<WatermillBKTask> watermillPubTaskProvider,
                                     final SQSListenerClient sqsClient) {
        final SQSConfig pickupSqsConfig = config.getSqsPickupConfig();
        List<SQSListener> sqsListeners = new ArrayList<>();
        IntStream.range(0, config.getListenerThreads()).forEach(
                x -> sqsListeners.add(new SQSListener(
                        sqsClient,
                        pickupSqsConfig.getWaitTimeSeconds(),
                        pickupSqsConfig.getMaxNumberOfMessages(),
                        pickupSqsConfig.getQueueUrl(),
                        new AsyncDispatcher(watermillPubTaskProvider.get(), pickupSqsConfig.getMaxNumberOfMessages())
                ))
        );
        return sqsListeners;
    }

    @Provides
    @Singleton
    public DeadLetterService getDLQService(final SQSListenerClient sqsListener, final SQSClient sqsSender) {
        final SQSConfig pickupSqsConfig = config.getSqsPickupConfig();
        return new DeadLetterService(
                sqsListener,
                sqsSender,
                pickupSqsConfig.getQueueUrl() + "_dlq",
                pickupSqsConfig.getQueueUrl()
        );
    }

    @Override
    public void configure() {
        bind(Clock.class).toInstance(Clock.systemUTC());
        bind(AmazonSQS.class).annotatedWith(Names.named("amazonSQSForListener"))
                .toInstance(AmazonSQSClientBuilder.standard().build());
        bind(AmazonSQS.class).annotatedWith(Names.named("amazonSQSForSender"))
                .toInstance(AmazonSQSClientBuilder.standard().build());
        bind(AmazonS3.class)
                .toInstance(AmazonS3ClientBuilder.standard().build());
        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().build());
        bind(WorkspaceService.class).to(S3WorkspaceService.class);
        bind(WatermillServiceConfig.class).toInstance(config.getWatermillServiceConfig());
    }

    @Provides
    @Singleton
    ManagedChannel getChannel(final WatermillBookingConfig configuration) {
        return NettyChannelBuilder.forAddress(configuration.getWatermillServiceConfig().getHost(),
                configuration.getWatermillServiceConfig().getPort())
                //.keepAliveTime(30, TimeUnit.SECONDS)
                //.keepAliveTimeout(30, TimeUnit.SECONDS)
                //.usePlaintext()
                .build();
    }

    @Provides
    @Singleton
    PublisherGrpc.PublisherStub getAsyncStub(final ManagedChannel channel) {
        return PublisherGrpc.newStub(channel);
    }

    @Provides
    @Singleton
    PublisherGrpc.PublisherBlockingStub getBlockingStub(final ManagedChannel channel) {
        return PublisherGrpc.newBlockingStub(channel);
    }

    @Provides
    @Singleton
    protected EventPublisher createEventPublisher(WatermillBookingConfig config, final SNSClient snsClient) {
        return new SNSEventPublisher(config.getSnsEventTopicArn(), snsClient);
    }
}