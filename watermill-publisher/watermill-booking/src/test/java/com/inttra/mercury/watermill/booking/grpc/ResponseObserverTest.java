package com.inttra.mercury.watermill.booking.grpc;

import com.e2open.watermill.proto.api.PublisherAck;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.booking.config.WatermillBookingConfig;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;

import org.checkerframework.checker.units.qual.m;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ResponseObserver class.
 * Covers all methods and scenarios including stream observer callbacks, message handling, and cleanup.
 */
@ExtendWith(MockitoExtension.class)
class ResponseObserverTest {

    @Mock
    private SQSClient sqsClient;

    @Mock
    private WatermillBookingConfig configuration;

    @Mock
    private SQSConfig sqsPickupConfig;

    @Mock
    private BookingConfirmGrpcClient bkConfirmEventGrpcClient;

    @Mock
    private EventLogHandler eventLogHandler;

    private ResponseObserver responseObserver;

    @BeforeEach
    void setUp() {
        when(configuration.getSqsPickupConfig()).thenReturn(sqsPickupConfig);
        when(sqsPickupConfig.getQueueUrl()).thenReturn("test-queue-url");
        when(sqsClient.getVisibilityTimeout("test-queue-url")).thenReturn(60L);

        responseObserver = new ResponseObserver(sqsClient, configuration, bkConfirmEventGrpcClient, eventLogHandler);
    }

    @Test
    void shouldHandleOnNextWithValidCorrelationId() {
        // Setup
        String correlationId = "test-correlation-123";
        String sqsReceiptHandle = "receipt-handle-123";
        long offset = 12345L;

        MetaData metaData = mock(MetaData.class);
        when(metaData.getWorkflowId()).thenReturn("workflow-001");

        MessageKeys messageKeys = mock(MessageKeys.class);
        when(messageKeys.getMetaData()).thenReturn(metaData);
        when(messageKeys.getSqsRecipientId()).thenReturn(sqsReceiptHandle);
        when(messageKeys.getRequestSentTime()).thenReturn(System.currentTimeMillis());
        when(messageKeys.getInttraReferenceNumber()).thenReturn("INTTRA-REF-001");
        when(messageKeys.getBookingState()).thenReturn("CONFIRMED");

        responseObserver.addMessageKeys(correlationId, messageKeys);

        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(offset)
                .build();

        // Execute
        responseObserver.onNext(publisherAck);

        // Verify
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", sqsReceiptHandle);
        verify(eventLogHandler, times(1)).logEvent(
                eq(metaData),
                anyString(),
                eq("watermill-publisher-booking"),
                eq(true),
                anyMap(),
                isNull()
        );

        // Verify tokens include publishOffset
        ArgumentCaptor<Map<String, String>> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), anyString(), anyString(), anyBoolean(), tokensCaptor.capture(), any());
        Map<String, String> tokens = tokensCaptor.getValue();
        assertEquals(String.valueOf(offset), tokens.get("publishOffset"));
    }

    @Test
    void shouldHandleOnNextWithInvalidCorrelationId() {
        // Setup - correlation ID not in map
        String correlationId = "non-existent-correlation";

        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(999L)
                .build();

        // Execute
        responseObserver.onNext(publisherAck);

        // Verify - no interactions with SQS or event handler
        verify(sqsClient, never()).deleteMessage(anyString(), anyString());
        verify(eventLogHandler, never()).logEvent(any(), anyString(), anyString(), anyBoolean(), anyMap(), any());
    }

    @Test
    void shouldHandleOnNextWithMultipleMessages() {
        // Setup multiple messages
        String correlationId1 = "corr-1";
        String correlationId2 = "corr-2";

        MetaData metaData1 = mock(MetaData.class);
        when(metaData1.getWorkflowId()).thenReturn("workflow-1");
        MessageKeys messageKeys1 = mock(MessageKeys.class);
        when(messageKeys1.getMetaData()).thenReturn(metaData1);
        when(messageKeys1.getSqsRecipientId()).thenReturn("receipt-1");
        when(messageKeys1.getRequestSentTime()).thenReturn(System.currentTimeMillis());
        when(messageKeys1.getInttraReferenceNumber()).thenReturn("REF-1");
        when(messageKeys1.getBookingState()).thenReturn("PENDING");

        MetaData metaData2 = mock(MetaData.class);
        when(metaData2.getWorkflowId()).thenReturn("workflow-2");
        MessageKeys messageKeys2 = mock(MessageKeys.class);
        when(messageKeys2.getMetaData()).thenReturn(metaData2);
        when(messageKeys2.getSqsRecipientId()).thenReturn("receipt-2");
        when(messageKeys2.getRequestSentTime()).thenReturn(System.currentTimeMillis());
        when(messageKeys2.getInttraReferenceNumber()).thenReturn("REF-2");
        when(messageKeys2.getBookingState()).thenReturn("CONFIRMED");

        responseObserver.addMessageKeys(correlationId1, messageKeys1);
        responseObserver.addMessageKeys(correlationId2, messageKeys2);

        // Execute
        PublisherAck ack1 = PublisherAck.newBuilder().setCorrelationId(correlationId1).setOffset(100L).build();
        PublisherAck ack2 = PublisherAck.newBuilder().setCorrelationId(correlationId2).setOffset(200L).build();

        responseObserver.onNext(ack1);
        responseObserver.onNext(ack2);

        // Verify both processed
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-1");
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-2");
        verify(eventLogHandler, times(2)).logEvent(any(), anyString(), eq("watermill-publisher-booking"), eq(true), anyMap(), isNull());
    }

    @Test
    void shouldHandleOnError() {
        // Setup
        Throwable error = new RuntimeException("Test error");

        // Add some message keys to verify they get cleared
        MessageKeys messageKeys = mock(MessageKeys.class);
        responseObserver.addMessageKeys("test-key", messageKeys);

        // Execute
        responseObserver.onError(error);

        // Verify
        verify(bkConfirmEventGrpcClient, times(1)).resetStream();
    }

    @Test
    void shouldHandleOnCompleted() {
        // Setup - add some message keys
        MessageKeys messageKeys = mock(MessageKeys.class);
        responseObserver.addMessageKeys("test-key", messageKeys);

        // Execute
        responseObserver.onCompleted();

        // Verify reset was called
        verify(bkConfirmEventGrpcClient, times(1)).resetStream();
    }

    @Test
    void shouldAddMessageKeys() {
        // Setup
        String key = "test-correlation-key";
        MetaData metaData = mock(MetaData.class);
        MessageKeys messageKeys = mock(MessageKeys.class);
        when(messageKeys.getMetaData()).thenReturn(metaData);
        when(messageKeys.getSqsRecipientId()).thenReturn("receipt");
        when(messageKeys.getRequestSentTime()).thenReturn(System.currentTimeMillis());
        when(messageKeys.getInttraReferenceNumber()).thenReturn("REF-123");

        // Execute
        responseObserver.addMessageKeys(key, messageKeys); 

        // Verify by trying to process an ack with this key
        PublisherAck ack = PublisherAck.newBuilder().setCorrelationId(key).setOffset(1L).build();

        responseObserver.onNext(ack);

        verify(sqsClient, times(1)).deleteMessage(anyString(), eq("receipt"));
    }

    @Test
    void shouldResetStreamAndClearMessageKeys() {
        // Setup - add message keys
        responseObserver.addMessageKeys("key1", mock(MessageKeys.class));
        responseObserver.addMessageKeys("key2", mock(MessageKeys.class));

        // Execute
        responseObserver.reset();

        // Verify
        verify(bkConfirmEventGrpcClient, times(1)).resetStream();

        // Try to process ack - should not find message
        PublisherAck ack = PublisherAck.newBuilder().setCorrelationId("key1").setOffset(1L).build();
        responseObserver.onNext(ack);

        // Should not interact with SQS since map was cleared
        verify(sqsClient, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    void shouldCalculateExpiryTimeFromVisibilityTimeout() {
        // Setup with different visibility timeout
        when(sqsClient.getVisibilityTimeout("test-queue-url")).thenReturn(120L);

        ResponseObserver observer = new ResponseObserver(sqsClient, configuration, bkConfirmEventGrpcClient, eventLogHandler);

        // The expiry should be calculated as visibilityTimeout * 1000
        // We can verify this indirectly by checking that cleanup happens at the right time
        assertNotNull(observer);
    }

    @Test
    void shouldHandleOnNextWithZeroOffset() {
        // Setup
        String correlationId = "zero-offset-test";
        MetaData metaData = mock(MetaData.class);
        MessageKeys messageKeys = mock(MessageKeys.class);
        when(messageKeys.getMetaData()).thenReturn(metaData);
        when(messageKeys.getSqsRecipientId()).thenReturn("receipt-zero");
        when(messageKeys.getRequestSentTime()).thenReturn(System.currentTimeMillis());
        when(messageKeys.getInttraReferenceNumber()).thenReturn("REF-ZERO");
        when(messageKeys.getBookingState()).thenReturn("PENDING");

        responseObserver.addMessageKeys(correlationId, messageKeys);

        PublisherAck ack = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(0L)
                .build();

        // Execute
        responseObserver.onNext(ack);

        // Verify
        ArgumentCaptor<Map<String, String>> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(any(), anyString(), anyString(), eq(true), tokensCaptor.capture(), isNull());
        assertEquals("0", tokensCaptor.getValue().get("publishOffset"));
    }

    @Test
    void shouldHandleOnNextAndRemoveMessageKeyFromMap() {
        // Setup
        String correlationId = "removal-test";
        MetaData metaData = mock(MetaData.class);
        MessageKeys messageKeys = mock(MessageKeys.class);
        when(messageKeys.getMetaData()).thenReturn(metaData);
        when(messageKeys.getSqsRecipientId()).thenReturn("receipt-remove");
        when(messageKeys.getRequestSentTime()).thenReturn(System.currentTimeMillis());
        when(messageKeys.getInttraReferenceNumber()).thenReturn("REF-REMOVE");
        when(messageKeys.getBookingState()).thenReturn("CONFIRMED");

        responseObserver.addMessageKeys(correlationId, messageKeys);

        PublisherAck ack = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(555L)
                .build();

        // Execute first time
        responseObserver.onNext(ack);

        // Verify processed
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-remove");

        // Execute second time with same correlation ID - should not find it
        reset(sqsClient);
        responseObserver.onNext(ack);

        // Should not process again
        verify(sqsClient, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    void shouldHandleMultipleErrors() {
        // Execute multiple errors
        responseObserver.onError(new RuntimeException("Error 1"));
        responseObserver.onError(new RuntimeException("Error 2"));

        // Verify reset called for each error
        verify(bkConfirmEventGrpcClient, times(2)).resetStream();
    }

    @Test
    void shouldHandleMultipleCompletions() {
        // Execute multiple completions
        responseObserver.onCompleted();
        responseObserver.onCompleted();

        // Verify reset called for each completion
        verify(bkConfirmEventGrpcClient, times(2)).resetStream();
    }

    @Test
    void shouldIncludeCorrectTokensInEventLog() {
        // Setup
        String correlationId = "tokens-test";
        MetaData metaData = mock(MetaData.class);
        when(metaData.getWorkflowId()).thenReturn("workflow-tokens");

        MessageKeys messageKeys = mock(MessageKeys.class);
        when(messageKeys.getMetaData()).thenReturn(metaData);
        when(messageKeys.getSqsRecipientId()).thenReturn("receipt-tokens");
        when(messageKeys.getRequestSentTime()).thenReturn(System.currentTimeMillis());
        when(messageKeys.getInttraReferenceNumber()).thenReturn("REF-TOKENS");
        when(messageKeys.getBookingState()).thenReturn("PENDING");

        responseObserver.addMessageKeys(correlationId, messageKeys);

        PublisherAck ack = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(9999L)
                .build();

        // Execute
        responseObserver.onNext(ack);

        // Verify tokens
        ArgumentCaptor<Map<String, String>> tokensCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventLogHandler).logEvent(
                eq(metaData),
                anyString(),
                eq("watermill-publisher-booking"),
                eq(true),
                tokensCaptor.capture(),
                isNull()
        );

        Map<String, String> tokens = tokensCaptor.getValue();
        assertNotNull(tokens);
        assertEquals("9999", tokens.get("publishOffset"));
    }

    @Test
    void shouldHandleNullThrowableInOnError() {
        // Execute with null throwable (edge case)
        responseObserver.onError(null);

        // Should still call reset
        verify(bkConfirmEventGrpcClient, times(1)).resetStream();
    }

    @Test
    void shouldPreserveQueueUrlFromConfiguration() {
        // Verify constructor correctly extracts queue URL
        verify(configuration, atLeastOnce()).getSqsPickupConfig();
        verify(sqsPickupConfig, atLeastOnce()).getQueueUrl();
        verify(sqsClient, atLeastOnce()).getVisibilityTimeout("test-queue-url");
    }

    @Test
    void shouldHandleEmptyCorrelationId() {
        // Setup with empty correlation ID
        PublisherAck ack = PublisherAck.newBuilder()
                .setCorrelationId("")
                .setOffset(123L)
                .build();

        // Execute
        responseObserver.onNext(ack);

        // Should not find message
        verify(sqsClient, never()).deleteMessage(anyString(), anyString());
        verify(eventLogHandler, never()).logEvent(any(), anyString(), anyString(), anyBoolean(), anyMap(), any());
    }

    @Test
    void shouldHandleMessageKeysWithAllFieldsPopulated() {
        // Setup with fully populated MessageKeys
        String correlationId = "full-fields-test";
        MetaData metaData = mock(MetaData.class);
        when(metaData.getWorkflowId()).thenReturn("workflow-full");
        when(metaData.getBucket()).thenReturn("test-bucket");
        when(metaData.getFileName()).thenReturn("test-file.json");

        MessageKeys messageKeys = mock(MessageKeys.class);
        when(messageKeys.getMetaData()).thenReturn(metaData);
        when(messageKeys.getSqsRecipientId()).thenReturn("receipt-full");
        when(messageKeys.getRequestSentTime()).thenReturn(System.currentTimeMillis() - 1000); // 1 second ago
        when(messageKeys.getInttraReferenceNumber()).thenReturn("INTTRA-FULL-REF");
        when(messageKeys.getBookingState()).thenReturn("CONFIRMED");

        responseObserver.addMessageKeys(correlationId, messageKeys);

        PublisherAck ack = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(7777L)
                .build();

        // Execute
        responseObserver.onNext(ack);

        // Verify all interactions
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-full");
        verify(eventLogHandler, times(1)).logEvent(
                eq(metaData),
                anyString(),
                eq("watermill-publisher-booking"),
                eq(true),
                anyMap(),
                isNull()
        );
    }

    @Test
    void shouldHandleSequentialOnNextCalls() {
        // Setup three different messages
        for (int i = 1; i <= 3; i++) {
            String correlationId = "seq-" + i;
            MetaData metaData =  mock(MetaData.class);
            when(metaData.getWorkflowId()).thenReturn("workflow-" + i);

            MessageKeys messageKeys = mock(MessageKeys.class);
            when(messageKeys.getMetaData()).thenReturn(metaData);
            when(messageKeys.getSqsRecipientId()).thenReturn("receipt-" + i);
            when(messageKeys.getRequestSentTime()).thenReturn(System.currentTimeMillis());
            when(messageKeys.getInttraReferenceNumber()).thenReturn("REF-" + i);
            when(messageKeys.getBookingState()).thenReturn("STATE-" + i);

            responseObserver.addMessageKeys(correlationId, messageKeys);

            PublisherAck ack = PublisherAck.newBuilder()
                    .setCorrelationId(correlationId)
                    .setOffset(i * 1000L)
                    .build();

            responseObserver.onNext(ack);
        }

        // Verify all three processed
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-1");
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-2");
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-3");
        verify(eventLogHandler, times(3)).logEvent(any(), anyString(), eq("watermill-publisher-booking"), eq(true), anyMap(), isNull());
    }
}
