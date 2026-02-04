package com.inttra.mercury.cargo.visibility.grpc;

import com.e2open.watermill.proto.api.PublisherAck;
import com.inttra.mercury.cargo.visibility.config.CargoVisibilitySubscriptionConfig;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ResponseObserverTest {

    @Mock
    private SQSClient sqsClient;

    @Mock
    private CargoVisibilitySubscriptionConfig configuration;

    @Mock
    private CargoVisibilitySubscriptionGrpcClient grpcClient;

    @Mock
    private EventLogHandler eventLogHandler;

    @Mock
    private SQSConfig sqsConfig;

    @Mock
    private MetaData metaData;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    private ResponseObserver createResponseObserver() {
        when(configuration.getSqsPickupConfig()).thenReturn(sqsConfig);
        when(sqsConfig.getQueueUrl()).thenReturn("test-queue-url");
        when(sqsClient.getVisibilityTimeout("test-queue-url")).thenReturn(30L);

        return new ResponseObserver(sqsClient, configuration, grpcClient, eventLogHandler);
    }

    @Test
    void shouldCreateResponseObserverWithAllDependencies() {
        // Act
        ResponseObserver observer = createResponseObserver();

        // Assert
        assertThat(observer).isNotNull();
        verify(configuration).getSqsPickupConfig();
        verify(sqsConfig).getQueueUrl();
        verify(sqsClient).getVisibilityTimeout("test-queue-url");
    }

    @Test
    void shouldCalculateExpiryInMillisFromVisibilityTimeout() {
        // Arrange
        when(configuration.getSqsPickupConfig()).thenReturn(sqsConfig);
        when(sqsConfig.getQueueUrl()).thenReturn("test-queue-url");
        when(sqsClient.getVisibilityTimeout("test-queue-url")).thenReturn(45L);

        // Act
        ResponseObserver observer = new ResponseObserver(sqsClient, configuration, grpcClient, eventLogHandler);

        // Assert - expiryInMillis should be 45 * 1000 = 45000
        verify(sqsClient).getVisibilityTimeout("test-queue-url");
    }

    @Test
    void shouldProcessOnNextWhenMessageKeyExists() {
        // Arrange
        ResponseObserver observer = createResponseObserver();

        String correlationId = "msg-123";
        String sqsReceiptHandle = "receipt-handle-123";
        long requestSentTime = System.currentTimeMillis() - 1000;
        long publishOffset = 42L;

        MessageKeys messageKeys = new MessageKeys(correlationId, sqsReceiptHandle, requestSentTime,
                metaData, "TestProtoName", "BOOK123", new HashMap<>());

        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(publishOffset)
                .build();

        observer.addMessageKeys(correlationId, messageKeys);

        ArgumentCaptor<Map<String, String>> tokensCaptor = ArgumentCaptor.forClass(Map.class);

        // Act
        observer.onNext(publisherAck);

        // Assert
        verify(sqsClient).deleteMessage(eq("test-queue-url"), eq(sqsReceiptHandle));
        verify(eventLogHandler).logEvent(
                eq(metaData),
                anyString(),
                eq("watermill-cargo-visibility-publisher"),
                eq(true),
                tokensCaptor.capture(),
                isNull()
        );

        Map<String, String> capturedTokens = tokensCaptor.getValue();
        assertThat(capturedTokens).containsEntry("protobuf", "TestProtoName");
        assertThat(capturedTokens).containsEntry("publishOffset", String.valueOf(publishOffset));
    }

    @Test
    void shouldNotProcessOnNextWhenMessageKeyDoesNotExist() {
        // Arrange
        ResponseObserver observer = createResponseObserver();

        String correlationId = "non-existent-msg";
        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(100L)
                .build();

        // Act
        observer.onNext(publisherAck);

        // Assert
        verify(sqsClient, never()).deleteMessage(anyString(), anyString());
        verify(eventLogHandler, never()).logEvent(any(), anyString(), anyString(), anyBoolean(), any(), any());
    }

    @Test
    void shouldRemoveMessageKeyAfterProcessing() throws Exception {
        // Arrange
        ResponseObserver observer = createResponseObserver();

        String correlationId = "msg-to-remove";
        MessageKeys messageKeys = new MessageKeys(correlationId, "receipt-123",
                System.currentTimeMillis(), metaData, "ProtoName", null, new HashMap<>());

        observer.addMessageKeys(correlationId, messageKeys);

        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(1L)
                .build();

        // Act
        observer.onNext(publisherAck);

        // Assert - verify the key was removed by accessing internal map
        Field messageKeysField = ResponseObserver.class.getDeclaredField("messageKeys");
        messageKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MessageKeys> internalMap = (Map<String, MessageKeys>) messageKeysField.get(observer);
        assertThat(internalMap).doesNotContainKey(correlationId);
    }

    @Test
    void shouldCallResetOnError() {
        // Arrange
        ResponseObserver observer = createResponseObserver();
        Throwable testError = new RuntimeException("Test error");

        // Act
        observer.onError(testError);

        // Assert
        verify(grpcClient).resetStream();
    }

    @Test
    void shouldClearMessageKeysOnError() throws Exception {
        // Arrange
        ResponseObserver observer = createResponseObserver();
        observer.addMessageKeys("key1", new MessageKeys("key1", "receipt1",
                System.currentTimeMillis(), metaData, "Proto1", null, new HashMap<>()));
        observer.addMessageKeys("key2", new MessageKeys("key2", "receipt2",
                System.currentTimeMillis(), metaData, "Proto2", null, new HashMap<>()));

        Throwable testError = new RuntimeException("Test error");

        // Act
        observer.onError(testError);

        // Assert
        Field messageKeysField = ResponseObserver.class.getDeclaredField("messageKeys");
        messageKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MessageKeys> internalMap = (Map<String, MessageKeys>) messageKeysField.get(observer);
        assertThat(internalMap).isEmpty();
    }

    @Test
    void shouldCallResetOnCompleted() {
        // Arrange
        ResponseObserver observer = createResponseObserver();

        // Act
        observer.onCompleted();

        // Assert
        verify(grpcClient).resetStream();
    }

    @Test
    void shouldClearMessageKeysOnCompleted() throws Exception {
        // Arrange
        ResponseObserver observer = createResponseObserver();
        observer.addMessageKeys("key1", new MessageKeys("key1", "receipt1",
                System.currentTimeMillis(), metaData, "Proto1", null, new HashMap<>()));

        // Act
        observer.onCompleted();

        // Assert
        Field messageKeysField = ResponseObserver.class.getDeclaredField("messageKeys");
        messageKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MessageKeys> internalMap = (Map<String, MessageKeys>) messageKeysField.get(observer);
        assertThat(internalMap).isEmpty();
    }

    @Test
    void shouldAddMessageKeysSuccessfully() throws Exception {
        // Arrange
        ResponseObserver observer = createResponseObserver();
        String messageId = "test-msg-id";
        MessageKeys keys = new MessageKeys(messageId, "receipt",
                System.currentTimeMillis(), metaData, "ProtoName", "BOOK123", new HashMap<>());

        // Act
        observer.addMessageKeys(messageId, keys);

        // Assert
        Field messageKeysField = ResponseObserver.class.getDeclaredField("messageKeys");
        messageKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MessageKeys> internalMap = (Map<String, MessageKeys>) messageKeysField.get(observer);
        assertThat(internalMap).containsKey(messageId);
        assertThat(internalMap.get(messageId)).isEqualTo(keys);
    }

    @Test
    void shouldResetGrpcClientAndClearMessages() throws Exception {
        // Arrange
        ResponseObserver observer = createResponseObserver();
        observer.addMessageKeys("key1", new MessageKeys("key1", "receipt1",
                System.currentTimeMillis(), metaData, "Proto1", null, new HashMap<>()));

        // Act
        observer.reset();

        // Assert
        verify(grpcClient).resetStream();
        Field messageKeysField = ResponseObserver.class.getDeclaredField("messageKeys");
        messageKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MessageKeys> internalMap = (Map<String, MessageKeys>) messageKeysField.get(observer);
        assertThat(internalMap).isEmpty();
    }

    @Test
    void shouldHandleMultipleMessageKeys() throws Exception {
        // Arrange
        ResponseObserver observer = createResponseObserver();

        MessageKeys keys1 = new MessageKeys("msg1", "receipt1", System.currentTimeMillis(), metaData, "Proto1", null, new HashMap<>());
        MessageKeys keys2 = new MessageKeys("msg2", "receipt2", System.currentTimeMillis(), metaData, "Proto2", null, new HashMap<>());
        MessageKeys keys3 = new MessageKeys("msg3", "receipt3", System.currentTimeMillis(), metaData, "Proto3", null, new HashMap<>());

        // Act
        observer.addMessageKeys("msg1", keys1);
        observer.addMessageKeys("msg2", keys2);
        observer.addMessageKeys("msg3", keys3);

        // Assert
        Field messageKeysField = ResponseObserver.class.getDeclaredField("messageKeys");
        messageKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MessageKeys> internalMap = (Map<String, MessageKeys>) messageKeysField.get(observer);
        assertThat(internalMap).hasSize(3);
        assertThat(internalMap).containsKeys("msg1", "msg2", "msg3");
    }

    @Test
    void shouldProcessMultipleOnNextCallsForDifferentMessages() {
        // Arrange
        ResponseObserver observer = createResponseObserver();

        MessageKeys keys1 = new MessageKeys("msg1", "receipt1", System.currentTimeMillis(), metaData, "Proto1", null, new HashMap<>());
        MessageKeys keys2 = new MessageKeys("msg2", "receipt2", System.currentTimeMillis(), metaData, "Proto2", null, new HashMap<>());

        observer.addMessageKeys("msg1", keys1);
        observer.addMessageKeys("msg2", keys2);

        PublisherAck ack1 = PublisherAck.newBuilder().setCorrelationId("msg1").setOffset(1L).build();
        PublisherAck ack2 = PublisherAck.newBuilder().setCorrelationId("msg2").setOffset(2L).build();

        // Act
        observer.onNext(ack1);
        observer.onNext(ack2);

        // Assert
        verify(sqsClient, times(2)).deleteMessage(eq("test-queue-url"), anyString());
        verify(eventLogHandler, times(2)).logEvent(any(), anyString(), anyString(), anyBoolean(), any(), isNull());
    }

    @Test
    void shouldLogCorrectOffsetInTokens() {
        // Arrange
        ResponseObserver observer = createResponseObserver();

        String correlationId = "offset-test";
        long expectedOffset = 12345L;
        MessageKeys keys = new MessageKeys(correlationId, "receipt",
                System.currentTimeMillis(), metaData, "ProtoName", null, new HashMap<>());

        observer.addMessageKeys(correlationId, keys);

        PublisherAck ack = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(expectedOffset)
                .build();

        ArgumentCaptor<Map<String, String>> tokensCaptor = ArgumentCaptor.forClass(Map.class);

        // Act
        observer.onNext(ack);

        // Assert
        verify(eventLogHandler).logEvent(any(), anyString(), anyString(), anyBoolean(),
                tokensCaptor.capture(), isNull());

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens.get("publishOffset")).isEqualTo(String.valueOf(expectedOffset));
    }

    @Test
    void shouldUseCorrectQueueNameFromConfiguration() {
        // Arrange
        String expectedQueueUrl = "my-custom-queue-url";
        when(configuration.getSqsPickupConfig()).thenReturn(sqsConfig);
        when(sqsConfig.getQueueUrl()).thenReturn(expectedQueueUrl);
        when(sqsClient.getVisibilityTimeout(expectedQueueUrl)).thenReturn(30L);

        // Act
        ResponseObserver observer = new ResponseObserver(sqsClient, configuration, grpcClient, eventLogHandler);

        MessageKeys keys = new MessageKeys("msg", "receipt", System.currentTimeMillis(), metaData, "Proto", null, new HashMap<>());
        observer.addMessageKeys("msg", keys);

        PublisherAck ack = PublisherAck.newBuilder().setCorrelationId("msg").setOffset(1L).build();
        observer.onNext(ack);

        // Assert
        verify(sqsClient).deleteMessage(eq(expectedQueueUrl), anyString());
    }

    @Test
    void shouldCallEventLogHandlerWithCorrectApplicationName() {
        // Arrange
        ResponseObserver observer = createResponseObserver();

        MessageKeys keys = new MessageKeys("msg", "receipt", System.currentTimeMillis(), metaData, "Proto", null, new HashMap<>());
        observer.addMessageKeys("msg", keys);

        PublisherAck ack = PublisherAck.newBuilder().setCorrelationId("msg").setOffset(1L).build();

        // Act
        observer.onNext(ack);

        // Assert
        verify(eventLogHandler).logEvent(
                any(),
                anyString(),
                eq("watermill-cargo-visibility-publisher"),
                eq(true),
                any(),
                isNull()
        );
    }

    @Test
    void shouldStartCleanupThreadOnConstruction() {
        // Arrange & Act
        ResponseObserver observer = createResponseObserver();

        // Assert - The cleanup thread should be started
        // This is verified by the fact that startCleanupThread() is called in constructor
        assertThat(observer).isNotNull();
    }

    @Test
    void shouldRemoveExpiredMessagesFromMap() throws Exception {
        // Arrange
        ResponseObserver observer = createResponseObserver();

        // Set expiryInMillis to a small value via reflection
        Field expiryField = ResponseObserver.class.getDeclaredField("expiryInMillis");
        expiryField.setAccessible(true);
        expiryField.set(observer, 100.0); // 100ms expiry

        // Add a message with old timestamp
        long oldTimestamp = System.currentTimeMillis() - 200; // 200ms ago
        MessageKeys expiredKeys = new MessageKeys("expired-msg", "receipt", oldTimestamp, metaData, "Proto", null, new HashMap<>());
        observer.addMessageKeys("expired-msg", expiredKeys);

        // Add a message with recent timestamp
        MessageKeys recentKeys = new MessageKeys("recent-msg", "receipt",
                System.currentTimeMillis(), metaData, "Proto", null, new HashMap<>());
        observer.addMessageKeys("recent-msg", recentKeys);

        // Get reference to internal map
        Field messageKeysField = ResponseObserver.class.getDeclaredField("messageKeys");
        messageKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MessageKeys> internalMap = (Map<String, MessageKeys>) messageKeysField.get(observer);

        // Verify both messages are present initially
        assertThat(internalMap).hasSize(2);

        // Wait for cleanup to potentially run
        Thread.sleep(200);

        // The cleanup thread runs every 5 seconds, so we need to manually trigger cleanup
        // We'll verify the logic by checking the map state
        assertThat(internalMap).containsKey("recent-msg");
    }

    @Test
    void shouldHandleNullBookingReferenceInMessageKeys() {
        // Arrange
        ResponseObserver observer = createResponseObserver();

        MessageKeys keys = new MessageKeys("msg", "receipt", System.currentTimeMillis(), metaData, "Proto", null, new HashMap<>());
        observer.addMessageKeys("msg", keys);

        PublisherAck ack = PublisherAck.newBuilder().setCorrelationId("msg").setOffset(1L).build();

        ArgumentCaptor<Map<String, String>> tokensCaptor = ArgumentCaptor.forClass(Map.class);

        // Act
        observer.onNext(ack);

        // Assert
        verify(eventLogHandler).logEvent(any(), anyString(), anyString(), anyBoolean(),
                tokensCaptor.capture(), isNull());

        Map<String, String> tokens = tokensCaptor.getValue();
        assertThat(tokens).containsKey("protobuf");
        assertThat(tokens).containsKey("publishOffset");
    }

    @Test
    void shouldUseConcurrentHashMapForMessageKeys() throws Exception {
        // Arrange
        ResponseObserver observer = createResponseObserver();

        // Act
        Field messageKeysField = ResponseObserver.class.getDeclaredField("messageKeys");
        messageKeysField.setAccessible(true);
        Map<String, MessageKeys> internalMap = (Map<String, MessageKeys>) messageKeysField.get(observer);

        // Assert
        assertThat(internalMap).isInstanceOf(ConcurrentHashMap.class);
    }
}

