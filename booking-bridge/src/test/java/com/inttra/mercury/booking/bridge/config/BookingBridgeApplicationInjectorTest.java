package com.inttra.mercury.booking.bridge.config;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.name.Names;
import com.inttra.mercury.booking.bridge.common.event.EventPublisher;
import com.inttra.mercury.booking.bridge.common.event.SNSEventPublisher;
import com.inttra.mercury.booking.bridge.common.listener.Listener;
import com.inttra.mercury.booking.bridge.common.listener.SQSListener;
import com.inttra.mercury.booking.bridge.common.messaging.SQSClient;
import com.inttra.mercury.booking.bridge.dao.XlogDetailDao;
import com.inttra.mercury.booking.bridge.inbound.BookingBridgeProcessorTask;
import com.inttra.mercury.cloudsdk.notification.api.NotificationService;
import com.inttra.mercury.config.ServiceDefinition;
import io.dropwizard.core.setup.Environment;
import jakarta.ws.rs.client.Client;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingBridgeApplicationInjectorTest {

    static BookingBridgeConfig bookingBridgeConfig;
    static Environment environment;

    @BeforeAll
    static void setUp() {
        bookingBridgeConfig = mock(BookingBridgeConfig.class);
        environment = mock(Environment.class);


        ServiceDefinition auth = new ServiceDefinition("auth", "uri");
        ServiceDefinition mr = new ServiceDefinition("message-register", "uri");
        when(bookingBridgeConfig.getServiceDefinitions()).thenReturn(List.of(auth, mr));
        when(bookingBridgeConfig.getWaitTimeSeconds()).thenReturn(1);
        when(bookingBridgeConfig.getMaxNumberOfMessages()).thenReturn(1);
        when(bookingBridgeConfig.getInQueueUrl()).thenReturn("dummy");
        when(bookingBridgeConfig.getSnsTopicARN()).thenReturn("arn:aws:sns:us-east-1:123456789:test-topic");
        when(bookingBridgeConfig.getMqConfig()).thenReturn(null);
    }

    @Test
    void testInstanceInjection() {
        BookingBridgeApplicationInjectorWrapper injectorModule = new BookingBridgeApplicationInjectorWrapper(bookingBridgeConfig, environment);
        Injector injector = Guice.createInjector(injectorModule);
        assertNotNull(injector.getInstance(SNSEventPublisher.class));
    }

    @Test
    void testInstanceInjectionGenerator() {

        BookingBridgeApplicationInjector injector = BookingBridgeApplicationInjectorWrapper.generator(bookingBridgeConfig, environment);
        assertNotNull(injector);
    }


    @Test
    void sqsListenerIsCreatedWithValidInputs() {
        SQSClient sqsClient = mock(SQSClient.class);
        BookingBridgeProcessorTask processorTask = mock(BookingBridgeProcessorTask.class);
        BookingBridgeConfig bookingBridgeConfig = mock(BookingBridgeConfig.class);

        when(bookingBridgeConfig.getWaitTimeSeconds()).thenReturn(10);
        when(bookingBridgeConfig.getMaxNumberOfMessages()).thenReturn(5);
        when(bookingBridgeConfig.getInQueueUrl()).thenReturn("test-queue-url");

        BookingBridgeApplicationInjector injector = new BookingBridgeApplicationInjector(bookingBridgeConfig, mock(Environment.class));
        SQSListener listener = injector.sqsListener(sqsClient, processorTask);

        assertNotNull(listener);
    }

    private static class BookingBridgeApplicationInjectorWrapper extends BookingBridgeApplicationInjector {
        public BookingBridgeApplicationInjectorWrapper(BookingBridgeConfig applicationConfig, Environment environment) {
            super(applicationConfig, environment);
        }

        @Override
        public void configure() {
            super.configure();
            // Only add test-specific bindings not already present in the main injector
            bind(SQSClient.class).toInstance(mock(SQSClient.class));
            bind(Client.class).toInstance(mock(Client.class));
            bind(Listener.class).to(SQSListener.class);
            bind(EventPublisher.class).to(SNSEventPublisher.class);
            bind(ServiceDefinition.class).annotatedWith(Names.named("auth"))
                    .toInstance(new ServiceDefinition("auth", "uri"));
            bind(ServiceDefinition.class).annotatedWith(Names.named("message-register"))
                    .toInstance(new ServiceDefinition("message-register", "uri"));
            bind(ExecutorService.class).annotatedWith(Names.named("processor"))
                    .toInstance(Executors.newSingleThreadExecutor());
            
            // Mock dependencies that require AWS setup or modules not installed in tests
            bind(XlogDetailDao.class).toInstance(mock(XlogDetailDao.class));
            bind(NotificationService.class).toInstance(mock(NotificationService.class));
        }
    }
}
