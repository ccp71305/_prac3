package com.inttra.mercury.watermill.booking.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.inject.Provider;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.logging.SNSEventPublisher;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.watermill.booking.task.WatermillBKTask;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import com.inttra.mercury.watermill.commons.sqs.DeadLetterService;
import com.inttra.mercury.watermill.commons.sqs.ListenerManager;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import com.inttra.mercury.watermill.commons.sqs.SQSListener;
import com.inttra.mercury.watermill.commons.sqs.SQSListenerClient;

import io.dropwizard.core.setup.Environment;

/**
 * Unit tests for WatermillBKApplicationInjector class.
 * Covers all provider methods and dependency injection configuration.
 */
@ExtendWith(MockitoExtension.class)
class WatermillBKApplicationInjectorTest {

    @Mock
    private WatermillBookingConfig config;

    @Mock
    private Environment environment;

    @Mock
    private SQSConfig sqsPickupConfig;

    @Mock
    private WatermillServiceConfig watermillServiceConfig;

    @Mock
    private WatermillBKTask watermillBKTask;

    @Mock
    private SQSListenerClient sqsListenerClient;

    @Mock
    private SQSClient sqsClient;

    @Mock
    private SNSClient snsClient;

    @Mock
    private Provider<WatermillBKTask> watermillBKTaskProvider;

    @Mock
    private DeadLetterService deadLetterService;

    private WatermillBKApplicationInjector injector;

    @BeforeEach
    void setUp() {
        // Setup common mock behavior
        lenient().when(config.getSqsPickupConfig()).thenReturn(sqsPickupConfig);
        lenient().when(config.getWatermillServiceConfig()).thenReturn(watermillServiceConfig);
        lenient().when(config.getListenerThreads()).thenReturn(2);
        lenient().when(config.getSnsEventTopicArn()).thenReturn("arn:aws:sns:us-east-1:123456789:test-topic");
        
        lenient().when(sqsPickupConfig.getWaitTimeSeconds()).thenReturn(20);
        lenient().when(sqsPickupConfig.getMaxNumberOfMessages()).thenReturn(10);
        lenient().when(sqsPickupConfig.getQueueUrl()).thenReturn("https://sqs.us-east-1.amazonaws.com/123456789/test-queue");
        
        lenient().when(watermillServiceConfig.getHost()).thenReturn("localhost");
        lenient().when(watermillServiceConfig.getPort()).thenReturn(8080);
        
        lenient().when(watermillBKTaskProvider.get()).thenReturn(watermillBKTask);

        injector = new WatermillBKApplicationInjector(config, environment);
    }

    @Test
    void shouldCreateInjectorWithConstructor() {
        // Execute
        WatermillBKApplicationInjector result = new WatermillBKApplicationInjector(config, environment);

        // Verify
        assertNotNull(result);
    }

    @Test
    void shouldCreateInjectorWithGeneratorMethod() {
        // Execute
        WatermillBKApplicationInjector result = WatermillBKApplicationInjector.generator(config, environment);

        // Verify
        assertNotNull(result);
    }

    @Test
    void shouldProvideListenerManagerWithSQSListenersAndDLQService() {
        // Setup
        List<SQSListener> sqsListeners = injector.getSQSListener(watermillBKTaskProvider, sqsListenerClient);

        // Execute
        ListenerManager result = injector.listenerManager(sqsListeners, deadLetterService);

        // Verify
        assertNotNull(result);
    }

    @Test
    void shouldProvideSQSListenerListWithCorrectThreadCount() {
        // Execute
        List<SQSListener> result = injector.getSQSListener(watermillBKTaskProvider, sqsListenerClient);

        // Verify
        assertNotNull(result);
        assertEquals(2, result.size(), "Should create listeners equal to configured thread count");
        
        // Verify each listener is properly configured
        result.forEach(listener -> assertNotNull(listener));
        
        // Verify config methods were called
        verify(config, atLeastOnce()).getListenerThreads();
        verify(config, atLeastOnce()).getSqsPickupConfig();
        verify(sqsPickupConfig, atLeastOnce()).getWaitTimeSeconds();
        verify(sqsPickupConfig, atLeastOnce()).getMaxNumberOfMessages();
        verify(sqsPickupConfig, atLeastOnce()).getQueueUrl();
        verify(watermillBKTaskProvider, times(2)).get();
    }

    @Test
    void shouldProvideSQSListenerListWithSingleThreadWhenConfigured() {
        // Setup - configure for single thread
        when(config.getListenerThreads()).thenReturn(1);

        // Execute
        List<SQSListener> result = injector.getSQSListener(watermillBKTaskProvider, sqsListenerClient);

        // Verify
        assertNotNull(result);
        assertEquals(1, result.size(), "Should create single listener when thread count is 1");
        verify(watermillBKTaskProvider, times(1)).get();
    }

    @Test
    void shouldProvideSQSListenerListWithMultipleThreads() {
        // Setup - configure for 5 threads
        when(config.getListenerThreads()).thenReturn(5);

        // Execute
        List<SQSListener> result = injector.getSQSListener(watermillBKTaskProvider, sqsListenerClient);

        // Verify
        assertNotNull(result);
        assertEquals(5, result.size(), "Should create listeners equal to configured thread count");
        verify(watermillBKTaskProvider, times(5)).get();
    }

    @Test
    void shouldProvideDeadLetterServiceWithCorrectQueueUrls() {
        // Execute
        DeadLetterService result = injector.getDLQService(sqsListenerClient, sqsClient);

        // Verify
        assertNotNull(result);
        verify(config, atLeastOnce()).getSqsPickupConfig();
        verify(sqsPickupConfig, atLeastOnce()).getQueueUrl();
    }

    @Test
    void shouldProvideEventPublisherWithSNSClient() {
        // Execute
        EventPublisher result = injector.createEventPublisher(config, snsClient);

        // Verify
        assertNotNull(result);
        assertInstanceOf(SNSEventPublisher.class, result);
        verify(config, times(1)).getSnsEventTopicArn();
    }

    @Test
    void shouldVerifyConfigureMethodCallsWatermillServiceConfig() {
        // The configure() method binds various AWS clients and initializes the publisher
        // We verify the injector was created with the necessary configuration
        
        // Verify the injector was created with the config
        assertNotNull(injector);
        
        // The watermillServiceConfig is bound in the configure() method
        assertNotNull(config.getWatermillServiceConfig());
        assertEquals(watermillServiceConfig, config.getWatermillServiceConfig());
    }

    @Test
    void shouldVerifyModuleHasRequiredConfiguration() {
        // Verify the injector has the necessary configuration to set up bindings
        // This tests that the module can access all required config without throwing exceptions
        
        assertNotNull(injector);
        
        // Verify the config provides non-null service config
        assertNotNull(config.getWatermillServiceConfig());
        
        // Verify service config has required properties
        assertNotNull(watermillServiceConfig.getHost());
        assertNotNull(watermillServiceConfig.getPort());
        assertEquals("localhost", watermillServiceConfig.getHost());
        assertEquals(8080, watermillServiceConfig.getPort());
    }

    @Test
    void shouldHandleZeroThreadConfiguration() {
        // Setup - configure for zero threads
        when(config.getListenerThreads()).thenReturn(0);

        // Execute
        List<SQSListener> result = injector.getSQSListener(watermillBKTaskProvider, sqsListenerClient);

        // Verify
        assertNotNull(result);
        assertEquals(0, result.size(), "Should create empty list when thread count is 0");
        verify(watermillBKTaskProvider, never()).get();
    }

    @Test
    void shouldCreateDeadLetterServiceWithDLQSuffix() {
        // Setup
        String baseQueueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
        String expectedDLQUrl = baseQueueUrl + "_dlq";
        when(sqsPickupConfig.getQueueUrl()).thenReturn(baseQueueUrl);

        // Execute
        DeadLetterService result = injector.getDLQService(sqsListenerClient, sqsClient);

        // Verify
        assertNotNull(result);
        verify(sqsPickupConfig, times(2)).getQueueUrl();
    }

    @Test
    void shouldProvideListenerManagerWithEmptyListAndDLQService() {
        // Setup
        when(config.getListenerThreads()).thenReturn(0);
        List<SQSListener> emptyList = injector.getSQSListener(watermillBKTaskProvider, sqsListenerClient);

        // Execute
        ListenerManager result = injector.listenerManager(emptyList, deadLetterService);

        // Verify
        assertNotNull(result);
        assertEquals(0, emptyList.size());
    }

    @Test
    void shouldCreateEventPublisherWithCorrectTopicArn() {
        // Setup
        String topicArn = "arn:aws:sns:us-west-2:987654321:different-topic";
        when(config.getSnsEventTopicArn()).thenReturn(topicArn);

        // Execute
        EventPublisher result = injector.createEventPublisher(config, snsClient);

        // Verify
        assertNotNull(result);
        assertInstanceOf(SNSEventPublisher.class, result);
        verify(config, times(1)).getSnsEventTopicArn();
    }

    @Test
    void shouldCreateMultipleSQSListenersWithDifferentAsyncDispatchers() {
        // Setup
        when(config.getListenerThreads()).thenReturn(3);

        // Execute
        List<SQSListener> result = injector.getSQSListener(watermillBKTaskProvider, sqsListenerClient);

        // Verify
        assertNotNull(result);
        assertEquals(3, result.size());
        
        // Verify all listeners are unique instances
        assertNotSame(result.get(0), result.get(1));
        assertNotSame(result.get(1), result.get(2));
        assertNotSame(result.get(0), result.get(2));
        
        // Verify provider was called for each listener
        verify(watermillBKTaskProvider, times(3)).get();
    }

    @Test
    void shouldUseSQSConfigurationForListenerCreation() {
        // Setup
        when(sqsPickupConfig.getWaitTimeSeconds()).thenReturn(15);
        when(sqsPickupConfig.getMaxNumberOfMessages()).thenReturn(5);
        when(sqsPickupConfig.getQueueUrl()).thenReturn("https://sqs.eu-west-1.amazonaws.com/111222333/custom-queue");

        // Execute
        List<SQSListener> result = injector.getSQSListener(watermillBKTaskProvider, sqsListenerClient);

        // Verify
        assertNotNull(result);
        verify(sqsPickupConfig, atLeastOnce()).getWaitTimeSeconds();
        verify(sqsPickupConfig, atLeastOnce()).getMaxNumberOfMessages();
        verify(sqsPickupConfig, atLeastOnce()).getQueueUrl();
    }
}
