package com.inttra.mercury.booking.bridge.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import com.inttra.mercury.booking.bridge.common.event.EventPublisher;
import com.inttra.mercury.booking.bridge.common.event.SNSEventPublisher;
import com.inttra.mercury.booking.bridge.common.listener.Listener;
import com.inttra.mercury.booking.bridge.common.listener.SQSListener;
import com.inttra.mercury.booking.bridge.common.messaging.SQSClient;
import com.inttra.mercury.booking.bridge.inbound.BookingBridgeProcessorTask;
import com.inttra.mercury.booking.bridge.mq.MQConfig;
import com.inttra.mercury.booking.bridge.mq.MQService;
import com.inttra.mercury.config.ServiceDefinition;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

/**
 * Guice module for Booking Bridge application dependency injection.
 * Uses cloud-sdk-api interfaces for SNS and SQS via BookingBridgeMessagingModule.
 */
@Slf4j
public class BookingBridgeApplicationInjector extends AbstractModule {

    private final BookingBridgeConfig bookingBridgeConfig;
    private final Environment environment;

    public BookingBridgeApplicationInjector(BookingBridgeConfig bookingConfig, Environment environment) {
        this.bookingBridgeConfig = bookingConfig;
        this.environment = environment;
    }

    public static BookingBridgeApplicationInjector generator(BookingBridgeConfig bc, Environment environment) {
        log.info("BookingBridgeApplicationInjector generator");
        return new BookingBridgeApplicationInjector(bc, environment);
    }

    @Provides
    @Singleton
    public SQSListener sqsListener(final SQSClient sqsClient, final BookingBridgeProcessorTask processorTask) {
        return new SQSListener(
                sqsClient,
                bookingBridgeConfig.getWaitTimeSeconds(),
                bookingBridgeConfig.getMaxNumberOfMessages(),
                bookingBridgeConfig.getInQueueUrl(),
                (messages, deleteCallback) -> processorTask.process(messages, deleteCallback)
        );
    }

    @Override
    public void configure() {
        log.info("BookingBridgeApplicationInjector configure - binding");

        bind(Listener.class).to(SQSListener.class);

        bind(EventPublisher.class).to(SNSEventPublisher.class);

        if (bookingBridgeConfig.getServiceDefinitions() != null) {
            bookingBridgeConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }


    }

    @Provides
    @Singleton
    MQService provideMQService() throws Exception {
        MQConfig mqConfig = bookingBridgeConfig.getMqConfig();
        return new MQService(mqConfig);
    }

}
