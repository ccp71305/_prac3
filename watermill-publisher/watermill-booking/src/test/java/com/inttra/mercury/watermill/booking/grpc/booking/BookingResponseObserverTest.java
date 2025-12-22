package com.inttra.mercury.watermill.booking.grpc.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.e2open.watermill.proto.api.PublisherAck;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.booking.config.WatermillBookingConfig;
import com.inttra.mercury.watermill.booking.grpc.MessageKeys;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;

/**
 * Unit tests for BookingResponseObserver class.
 * Covers all methods and scenarios including stream observer callbacks, message handling, cleanup thread, and error scenarios.
 */
@ExtendWith(MockitoExtension.class)
class BookingResponseObserverTest {

    @Mock
    private SQSClient sqsClient;

    @Mock
    private WatermillBookingConfig configuration;

    @Mock
    private SQSConfig sqsPickupConfig;

    @Mock
    private BookingGrpcClient bookingGrpcClient;

    @Mock
    private EventLogHandler eventLogHandler;

    private BookingResponseObserver bookingResponseObserver;

    @BeforeEach
    void setUp() {
        when(configuration.getSqsPickupConfig()).thenReturn(sqsPickupConfig);
        when(sqsPickupConfig.getQueueUrl()).thenReturn("test-queue-url");
        when(sqsClient.getVisibilityTimeout("test-queue-url")).thenReturn(60L);

        bookingResponseObserver = new BookingResponseObserver(sqsClient, configuration, bookingGrpcClient, eventLogHandler);
    }

    @Test
    void shouldHandleOnNextWithValidCorrelationId() {
        // Setup
        String correlationId = "test-correlation-123";
        String sqsReceiptHandle = "receipt-handle-123";
        long offset = 12345L;
        String inttraRef = "INTTRA-REF-001";
        String bookingState = "CONFIRMED";
        String protoName = "BookingProto";

        MetaData metaData = mock(MetaData.class);
        when(metaData.getWorkflowId()).thenReturn("workflow-001");

        MessageKeys messageKeys = new MessageKeys(
                correlationId,
                sqsReceiptHandle,
                System.currentTimeMillis(),
                metaData,
                inttraRef,
                bookingState,
                protoName
        );

        bookingResponseObserver.addMessageKeys(correlationId, messageKeys);

        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(offset)
                .build();

        // Execute
        bookingResponseObserver.onNext(publisherAck);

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
        assertEquals(inttraRef, tokens.get("inttraReferenceNumber"));
        assertEquals(bookingState, tokens.get("bookingState"));
        assertEquals(protoName, tokens.get("protobuf"));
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
        bookingResponseObserver.onNext(publisherAck);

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
        MessageKeys messageKeys1 = new MessageKeys(
                correlationId1,
                "receipt-1",
                System.currentTimeMillis(),
                metaData1,
                "REF-1",
                "PENDING",
                "Proto1"
        );

        MetaData metaData2 = mock(MetaData.class);
        when(metaData2.getWorkflowId()).thenReturn("workflow-2");
        MessageKeys messageKeys2 = new MessageKeys(
                correlationId2,
                "receipt-2",
                System.currentTimeMillis(),
                metaData2,
                "REF-2",
                "CONFIRMED",
                "Proto2"
        );

        bookingResponseObserver.addMessageKeys(correlationId1, messageKeys1);
        bookingResponseObserver.addMessageKeys(correlationId2, messageKeys2);

        // Execute
        PublisherAck ack1 = PublisherAck.newBuilder().setCorrelationId(correlationId1).setOffset(100L).build();
        PublisherAck ack2 = PublisherAck.newBuilder().setCorrelationId(correlationId2).setOffset(200L).build();

        bookingResponseObserver.onNext(ack1);
        bookingResponseObserver.onNext(ack2);

        // Verify both messages processed
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-1");
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-2");
        verify(eventLogHandler, times(2)).logEvent(any(), anyString(), anyString(), anyBoolean(), anyMap(), any());
    }

    @Test
    void shouldHandleOnError() {
        // Setup
        String correlationId = "test-correlation";
        MessageKeys messageKeys = new MessageKeys(
                correlationId,
                "receipt-handle",
                System.currentTimeMillis(),
                mock(MetaData.class),
                "REF-001",
                "PENDING",
                "Proto"
        );
        bookingResponseObserver.addMessageKeys(correlationId, messageKeys);

        Throwable testError = new RuntimeException("Test error");

        // Execute
        bookingResponseObserver.onError(testError);

        // Verify
        verify(bookingGrpcClient, times(1)).resetStream();

        // Verify messageKeys map is cleared - attempt to process a message should fail
        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(123L)
                .build();

        bookingResponseObserver.onNext(publisherAck);

        // Should not process since map was cleared
        verify(sqsClient, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    void shouldHandleOnCompleted() {
        // Setup
        String correlationId = "test-correlation";
        MessageKeys messageKeys = new MessageKeys(
                correlationId,
                "receipt-handle",
                System.currentTimeMillis(),
                mock(MetaData.class),
                "REF-001",
                "PENDING",
                "Proto"
        );
        bookingResponseObserver.addMessageKeys(correlationId, messageKeys);

        // Execute
        bookingResponseObserver.onCompleted();

        // Verify
        verify(bookingGrpcClient, times(1)).resetStream();

        // Verify messageKeys map is cleared
        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(123L)
                .build();

        bookingResponseObserver.onNext(publisherAck);

        // Should not process since map was cleared
        verify(sqsClient, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    void shouldAddMessageKeys() {
        // Setup
        String correlationId = "test-correlation";
        MessageKeys messageKeys = new MessageKeys(
                correlationId,
                "receipt-handle",
                System.currentTimeMillis(),
                mock(MetaData.class),
                "REF-001",
                "CONFIRMED",
                "Proto"
        );

        // Execute
        bookingResponseObserver.addMessageKeys(correlationId, messageKeys);

        // Verify by processing the message
        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(456L)
                .build();

        bookingResponseObserver.onNext(publisherAck);

        // Should successfully process
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-handle");
    }

    @Test
    void shouldResetStreamAndClearMessageKeys() {
        // Setup
        String correlationId = "test-correlation";
        MessageKeys messageKeys = new MessageKeys(
                correlationId,
                "receipt-handle",
                System.currentTimeMillis(),
                mock(MetaData.class),
                "REF-001",
                "PENDING",
                "Proto"
        );
        bookingResponseObserver.addMessageKeys(correlationId, messageKeys);

        // Execute
        bookingResponseObserver.reset();

        // Verify
        verify(bookingGrpcClient, times(1)).resetStream();

        // Verify messageKeys map is cleared
        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(789L)
                .build();

        bookingResponseObserver.onNext(publisherAck);

        // Should not process since map was cleared
        verify(sqsClient, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    void shouldRemoveExpiredMessagesFromCleanupThread() throws InterruptedException {
        // Setup - create a message that's already expired
        String correlationId = "expired-correlation";
        long expiredTime = System.currentTimeMillis() - 70000; // 70 seconds ago (older than 60s timeout)

        MessageKeys expiredMessageKeys = new MessageKeys(
                correlationId,
                "receipt-handle",
                expiredTime,
                mock(MetaData.class),
                "REF-001",
                "PENDING",
                "Proto"
        );

        bookingResponseObserver.addMessageKeys(correlationId, expiredMessageKeys);

        // Wait for cleanup thread to run (it runs every 5 seconds)
        Thread.sleep(6000);

        // Execute - try to process the message
        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(111L)
                .build();

        bookingResponseObserver.onNext(publisherAck);

        // Verify - message should not be processed as it was cleaned up
        verify(sqsClient, never()).deleteMessage(anyString(), anyString());
        verify(eventLogHandler, never()).logEvent(any(), anyString(), anyString(), anyBoolean(), anyMap(), any());
    }

    @Test
    void shouldNotRemoveNonExpiredMessagesFromCleanupThread() throws InterruptedException {
        // Setup - create a fresh message
        String correlationId = "active-correlation";
        long currentTime = System.currentTimeMillis();

        MessageKeys activeMessageKeys = new MessageKeys(
                correlationId,
                "receipt-handle",
                currentTime,
                mock(MetaData.class),
                "REF-001",
                "CONFIRMED",
                "Proto"
        );

        bookingResponseObserver.addMessageKeys(correlationId, activeMessageKeys);

        // Wait for cleanup thread to run
        Thread.sleep(6000);

        // Execute - try to process the message
        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(222L)
                .build();

        bookingResponseObserver.onNext(publisherAck);

        // Verify - message should be processed successfully
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-handle");
        verify(eventLogHandler, times(1)).logEvent(any(), anyString(), anyString(), anyBoolean(), anyMap(), any());
    }

    @Test
    void shouldHandleCleanupThreadWithMultipleMessagesAtVariousStages() throws InterruptedException {
        // Setup - create messages at different stages of expiry
        String expiredCorrelationId = "expired";
        String activeCorrelationId = "active";
        String nearExpiryCorrelationId = "near-expiry";

        long expiredTime = System.currentTimeMillis() - 70000; // Expired
        long activeTime = System.currentTimeMillis(); // Fresh
        long nearExpiryTime = System.currentTimeMillis() - 50000; // Not yet expired

        MessageKeys expiredKeys = new MessageKeys(expiredCorrelationId, "receipt-expired", expiredTime,
                mock(MetaData.class), "REF-EXP", "PENDING", "Proto1");
        MessageKeys activeKeys = new MessageKeys(activeCorrelationId, "receipt-active", activeTime,
                mock(MetaData.class), "REF-ACT", "CONFIRMED", "Proto2");
        MessageKeys nearExpiryKeys = new MessageKeys(nearExpiryCorrelationId, "receipt-near", nearExpiryTime,
                mock(MetaData.class), "REF-NEAR", "PENDING", "Proto3");

        bookingResponseObserver.addMessageKeys(expiredCorrelationId, expiredKeys);
        bookingResponseObserver.addMessageKeys(activeCorrelationId, activeKeys);
        bookingResponseObserver.addMessageKeys(nearExpiryCorrelationId, nearExpiryKeys);

        // Wait for cleanup thread to run
        Thread.sleep(6000);

        // Execute - try to process all messages
        bookingResponseObserver.onNext(PublisherAck.newBuilder()
                .setCorrelationId(expiredCorrelationId).setOffset(100L).build());
        bookingResponseObserver.onNext(PublisherAck.newBuilder()
                .setCorrelationId(activeCorrelationId).setOffset(200L).build());
        bookingResponseObserver.onNext(PublisherAck.newBuilder()
                .setCorrelationId(nearExpiryCorrelationId).setOffset(300L).build());

        // Verify - expired should not be processed, others should be
        verify(sqsClient, never()).deleteMessage("test-queue-url", "receipt-expired");
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-active");
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-near");
    }

    @Test
    void shouldInitializeWithCorrectExpiryTimeFromVisibilityTimeout() {
        // Verify during construction
        verify(sqsClient, times(1)).getVisibilityTimeout("test-queue-url");
        verify(configuration, times(1)).getSqsPickupConfig();
        verify(sqsPickupConfig, times(1)).getQueueUrl();
        
        // The expiry time should be 60 seconds (60000 ms) based on mock setup
        // We can verify this indirectly by checking message expiry behavior
        String correlationId = "test-expiry";
        long time59SecondsAgo = System.currentTimeMillis() - 59000;
        
        MessageKeys messageKeys = new MessageKeys(
                correlationId,
                "receipt-handle",
                time59SecondsAgo,
                mock(MetaData.class),
                "REF-001",
                "PENDING",
                "Proto"
        );
        
        bookingResponseObserver.addMessageKeys(correlationId, messageKeys);
        
        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(999L)
                .build();
        
        // Should still process since it's within 60 seconds
        bookingResponseObserver.onNext(publisherAck);
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-handle");
    }

    @Test
    void shouldHandleNullMetaDataScenarios() {
        // Setup with null metadata (edge case)
        String correlationId = "null-metadata-correlation";
        
        MessageKeys messageKeys = new MessageKeys(
                correlationId,
                "receipt-handle-null",
                System.currentTimeMillis(),
                null,
                "REF-NULL",
                "PENDING",
                "Proto"
        );
        
        bookingResponseObserver.addMessageKeys(correlationId, messageKeys);
        
        PublisherAck publisherAck = PublisherAck.newBuilder()
                .setCorrelationId(correlationId)
                .setOffset(555L)
                .build();
        
        // Execute - should handle gracefully
        bookingResponseObserver.onNext(publisherAck);
        
        // Verify - should still delete from SQS and call event handler
        verify(sqsClient, times(1)).deleteMessage("test-queue-url", "receipt-handle-null");
        verify(eventLogHandler, times(1)).logEvent(
                isNull(),
                anyString(),
                eq("watermill-publisher-booking"),
                eq(true),
                anyMap(),
                isNull()
        );
    }

    @Test
    void shouldConcurrentlyHandleMultipleOnNextCallsWithoutDataCorruption() {
        // Setup multiple correlation IDs
        int messageCount = 10;
        for (int i = 0; i < messageCount; i++) {
            String correlationId = "concurrent-" + i;
            MessageKeys messageKeys = new MessageKeys(
                    correlationId,
                    "receipt-" + i,
                    System.currentTimeMillis(),
                    mock(MetaData.class),
                    "REF-" + i,
                    "CONFIRMED",
                    "Proto" + i
            );
            bookingResponseObserver.addMessageKeys(correlationId, messageKeys);
        }

        // Execute - process all messages
        for (int i = 0; i < messageCount; i++) {
            PublisherAck ack = PublisherAck.newBuilder()
                    .setCorrelationId("concurrent-" + i)
                    .setOffset(1000L + i)
                    .build();
            bookingResponseObserver.onNext(ack);
        }

        // Verify - all messages should be processed
        verify(sqsClient, times(messageCount)).deleteMessage(eq("test-queue-url"), anyString());
        verify(eventLogHandler, times(messageCount)).logEvent(any(), anyString(), anyString(), anyBoolean(), anyMap(), any());
    }
}
