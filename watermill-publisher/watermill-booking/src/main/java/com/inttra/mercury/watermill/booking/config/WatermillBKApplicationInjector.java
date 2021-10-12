package com.inttra.mercury.watermill.booking.config;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import com.inttra.mercury.watermill.booking.listener.WatermillBKTask;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import com.inttra.mercury.watermill.commons.sqs.DeadLetterService;
import com.inttra.mercury.watermill.commons.sqs.ListenerManager;
import com.inttra.mercury.watermill.commons.sqs.SQSListener;
import com.inttra.mercury.watermill.commons.sqs.SQSListenerClient;
import com.inttra.mercury.watermill.commons.threaddispatcher.AsyncDispatcher;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Slf4j
public class WatermillBKApplicationInjector extends AbstractModule {
    private final WatermillBKApplicationConfig config;
    private final Environment environment;

    WatermillBKApplicationInjector(WatermillBKApplicationConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    public static WatermillBKApplicationInjector generator(WatermillBKApplicationConfig bc, Environment environment) {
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

    @Override
    public void configure() {
        bind(Clock.class).toInstance(Clock.systemUTC());
        bind(AmazonSQS.class).annotatedWith(Names.named("amazonSQSForListener"))
                .toInstance(AmazonSQSClientBuilder.standard().build());
        bind(AmazonSQS.class).annotatedWith(Names.named("amazonSQSForSender"))
                .toInstance(AmazonSQSClientBuilder.standard().build());
        bind(AmazonS3.class)
                .toInstance(AmazonS3ClientBuilder.standard().build());
    }
}