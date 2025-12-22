package com.inttra.mercury.watermill.booking.grpc;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.e2open.watermill.proto.api.PingAck;
import com.e2open.watermill.proto.api.PublisherGrpc;
import com.e2open.watermill.proto.logistics.BookingConfirmationChangeEvent;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.booking.config.PublisherInitializer;
import com.inttra.mercury.watermill.booking.config.WatermillBookingConfig;
import com.inttra.mercury.watermill.booking.config.WatermillServiceConfig;
import com.inttra.mercury.watermill.booking.transformer.BKConfirmProtobufTransformer;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;

import io.grpc.ManagedChannel;
import io.grpc.stub.StreamObserver;

/**
 * Unit tests for BookingConfirmGrpcClient class.
 * Covers all methods and scenarios including constructor, invoke, stream handling, and reconnection logic.
 */
@ExtendWith(MockitoExtension.class)
class BookingConfirmGrpcClientTest {

    @Mock
    private BKConfirmProtobufTransformer bkConfirmProtobufTransformer;

    @Mock
    private AuthCredentials authCredentials;

    @Mock
    private SQSClient sqsClient;

    @Mock
    private WatermillBookingConfig configuration;

    @Mock
    private WatermillServiceConfig watermillServiceConfig;

    @Mock
    private EventLogHandler eventLogHandler;

    @Mock
    private com.inttra.mercury.watermill.commons.config.SQSConfig sqsPickupConfig;

    @Mock
    private PublisherGrpc.PublisherStub asyncStub;

    @Mock
    private PublisherGrpc.PublisherBlockingStub blockingStub;

    @Mock
    private ManagedChannel managedChannel;

    @Mock
    private PublisherInitializer publisherInitializer;

    @Mock
    private StreamObserver<BookingConfirmationChangeEvent> requestObserver;

    private BookingConfirmGrpcClient bookingConfirmGrpcClient;

    @BeforeEach
    void setUp() {
        // Mock the singleton - using lenient to avoid UnnecessaryStubbingException
        lenient().when(configuration.getWatermillServiceConfig()).thenReturn(watermillServiceConfig);
        lenient().when(watermillServiceConfig.getHost()).thenReturn("localhost");
        lenient().when(watermillServiceConfig.getPort()).thenReturn(9090);
        
        // Mock SQS configuration
        lenient().when(configuration.getSqsPickupConfig()).thenReturn(sqsPickupConfig);
        lenient().when(sqsPickupConfig.getQueueUrl()).thenReturn("test-queue-url");
        lenient().when(sqsClient.getVisibilityTimeout("test-queue-url")).thenReturn(60L);
    }

    @Test
    void shouldInitializeClientWithAllDependencies() {
        try (MockedStatic<PublisherInitializer> mockedStatic = mockStatic(PublisherInitializer.class)) {
            mockedStatic.when(PublisherInitializer::getPublisherInitSingleton).thenReturn(publisherInitializer);
            when(publisherInitializer.getAsyncStub()).thenReturn(asyncStub);
            when(publisherInitializer.getBlockingStub()).thenReturn(blockingStub);

            // Mock the stub chain for observer creation
            PublisherGrpc.PublisherStub stubWithCredentials = mock(PublisherGrpc.PublisherStub.class);
            PublisherGrpc.PublisherStub stubWithCompression = mock(PublisherGrpc.PublisherStub.class);

            when(asyncStub.withCallCredentials(any())).thenReturn(stubWithCredentials);
            when(stubWithCredentials.withCompression(eq("gzip"))).thenReturn(stubWithCompression);
            when(stubWithCompression.publishBookingConfirmationMicroBatch(any())).thenReturn(requestObserver);

            // Execute
            bookingConfirmGrpcClient = new BookingConfirmGrpcClient(
                    bkConfirmProtobufTransformer,
                    authCredentials,
                    sqsClient,
                    configuration,
                    eventLogHandler
            );

            // Verify
            assertNotNull(bookingConfirmGrpcClient);
            verify(publisherInitializer, times(1)).getAsyncStub();
            verify(publisherInitializer, times(1)).getBlockingStub();
            verify(asyncStub, times(1)).withCallCredentials(authCredentials);
            verify(stubWithCredentials, times(1)).withCompression("gzip");
        }
    }

    @Test
    void shouldInvokeSuccessfullyAndSendMessage() {
        setupClientForInvokeTesting();

        // Setup test data
        String messageId = "confirm-msg-123";
        String sqsReceiptHandle = "receipt-123";
        String inttraRef = "INTTRA-REF-001";

        BookingConfirmationChangeEvent confirmEvent = BookingConfirmationChangeEvent.newBuilder()
                .setMessageId(messageId)
                .build();

        MetaData metaData = mock(MetaData.class);
        ConfirmPendingMessage confirmMessage = createMockConfirmMessage(inttraRef, BookingState.CONFIRM);

        // Execute
        bookingConfirmGrpcClient.invoke(confirmEvent, metaData, sqsReceiptHandle, confirmMessage);

        // Verify
        verify(requestObserver, times(1)).onNext(confirmEvent);
    }

    @Test
    void shouldHandleExceptionDuringInvokeAndResetStream() {
        setupClientForInvokeTesting();

        // Setup test data
        BookingConfirmationChangeEvent confirmEvent = BookingConfirmationChangeEvent.newBuilder()
                .setMessageId("msg-456")
                .build();

        MetaData metaData = mock(MetaData.class);
        ConfirmPendingMessage confirmMessage = createMockConfirmMessage("REF-002", BookingState.PENDING);

        // Mock exception during onNext
        doThrow(new RuntimeException("Stream error"))
                .when(requestObserver).onNext(any());

        // Execute and verify exception is thrown
        assertThrows(RuntimeException.class, () -> {
            bookingConfirmGrpcClient.invoke(confirmEvent, metaData, "receipt-456", confirmMessage);
        });
    }

    @Test
    void shouldNotHandleStreamTerminationWhenResetStreamIsFalse() {
        setupClientForInvokeTesting();

        // Execute - resetStream is false by default
        bookingConfirmGrpcClient.handleStreamTermination();

        // Verify no interactions with blocking stub
        verify(blockingStub, never()).withCallCredentials(any());
    }

    @Test
    void shouldHandleStreamTerminationWithSuccessfulPing() {
        setupClientForInvokeTesting();

        // Setup ping to succeed immediately
        PingAck successAck = PingAck.newBuilder()
                .setErrorCode(PingAck.ErrorCode.OK)
                .build();

        PublisherGrpc.PublisherBlockingStub blockingStubWithCredentials = mock(PublisherGrpc.PublisherBlockingStub.class);
        when(blockingStub.withCallCredentials(any())).thenReturn(blockingStubWithCredentials);
        when(blockingStubWithCredentials.ping(any())).thenReturn(successAck);

        // Trigger reset
        bookingConfirmGrpcClient.resetStream();

        // Execute
        bookingConfirmGrpcClient.handleStreamTermination();

        // Verify
        verify(requestObserver, times(1)).onCompleted();
        verify(blockingStubWithCredentials, times(1)).ping(any());
    }

    @Test
    void shouldHandleStreamTerminationWithFailedPingThenSuccess() throws InterruptedException {
        setupClientForInvokeTesting();

        // Setup ping to fail first, then succeed
        PingAck failAck = PingAck.newBuilder()
                .setErrorCode(PingAck.ErrorCode.UNAVAILABLE)
                .setError("Service unavailable")
                .build();

        PingAck successAck = PingAck.newBuilder()
                .setErrorCode(PingAck.ErrorCode.OK)
                .build();

        PublisherGrpc.PublisherBlockingStub blockingStubWithCredentials = mock(PublisherGrpc.PublisherBlockingStub.class);

        when(blockingStub.withCallCredentials(any())).thenReturn(blockingStubWithCredentials);
        when(blockingStubWithCredentials.ping(any()))
                .thenReturn(failAck)
                .thenReturn(successAck);

        try (MockedStatic<PublisherInitializer> mockedStatic = mockStatic(PublisherInitializer.class)) {
            mockedStatic.when(PublisherInitializer::getPublisherInitSingleton).thenReturn(publisherInitializer);
            when(publisherInitializer.initializeChannel(any())).thenReturn(managedChannel);
            when(publisherInitializer.initAsyncStub(any())).thenReturn(asyncStub);
            when(publisherInitializer.initBlockingStub(any())).thenReturn(blockingStub);

            // Trigger reset
            bookingConfirmGrpcClient.resetStream();

            // Execute in a separate thread to avoid infinite loop
            Thread testThread = new Thread(() -> {
                bookingConfirmGrpcClient.handleStreamTermination();
            });
            testThread.start();
            testThread.join(10000); // Wait max 10 seconds

            // Verify ping was called multiple times
            verify(blockingStubWithCredentials, atLeast(2)).ping(any());
        }
    }

    @Test
    void shouldHandleStreamTerminationWithPingException() throws InterruptedException {
        setupClientForInvokeTesting();

        // Setup ping to throw exception first, then succeed
        PingAck successAck = PingAck.newBuilder()
                .setErrorCode(PingAck.ErrorCode.OK)
                .build();

        PublisherGrpc.PublisherBlockingStub blockingStubWithCredentials = mock(PublisherGrpc.PublisherBlockingStub.class);

        when(blockingStub.withCallCredentials(any())).thenReturn(blockingStubWithCredentials);
        when(blockingStubWithCredentials.ping(any()))
                .thenThrow(new RuntimeException("Connection error"))
                .thenReturn(successAck);

        try (MockedStatic<PublisherInitializer> mockedStatic = mockStatic(PublisherInitializer.class)) {
            mockedStatic.when(PublisherInitializer::getPublisherInitSingleton).thenReturn(publisherInitializer);
            when(publisherInitializer.initializeChannel(any())).thenReturn(managedChannel);
            when(publisherInitializer.initAsyncStub(any())).thenReturn(asyncStub);
            when(publisherInitializer.initBlockingStub(any())).thenReturn(blockingStub);

            // Trigger reset
            bookingConfirmGrpcClient.resetStream();

            // Execute in a separate thread
            Thread testThread = new Thread(() -> {
                bookingConfirmGrpcClient.handleStreamTermination();
            });
            testThread.start();
            testThread.join(10000);

            // Verify exception handling
            verify(blockingStubWithCredentials, atLeast(2)).ping(any());
        }
    }

    @Test
    void shouldResetStreamFlag() {
        setupClientForInvokeTesting();

        // Execute
        bookingConfirmGrpcClient.resetStream();

        // Verify by checking handleStreamTermination triggers actions
        PingAck successAck = PingAck.newBuilder()
                .setErrorCode(PingAck.ErrorCode.OK)
                .build();

        PublisherGrpc.PublisherBlockingStub blockingStubWithCredentials = mock(PublisherGrpc.PublisherBlockingStub.class);
        when(blockingStub.withCallCredentials(any())).thenReturn(blockingStubWithCredentials);
        when(blockingStubWithCredentials.ping(any())).thenReturn(successAck);

        bookingConfirmGrpcClient.handleStreamTermination();

        // Verify onCompleted was called, indicating reset was true
        verify(requestObserver, times(1)).onCompleted();
    }

    @Test
    void shouldInvokeWithDifferentBookingStates() {
        setupClientForInvokeTesting();

        // Test with PENDING state
        invokeWithState(BookingState.PENDING);
        verify(requestObserver, times(1)).onNext(any());

        // Test with CONFIRM state
        invokeWithState(BookingState.CONFIRM);
        verify(requestObserver, times(2)).onNext(any());

        // Test with DECLINE state
        invokeWithState(BookingState.DECLINE);
        verify(requestObserver, times(3)).onNext(any());
    }

    @Test
    void shouldHandleInvokeWithVariousMessageIds() {
        setupClientForInvokeTesting();

        // Test multiple invocations with different message IDs
        for (int i = 0; i < 5; i++) {
            String messageId = "confirm-msg-" + i;
            BookingConfirmationChangeEvent event = BookingConfirmationChangeEvent.newBuilder()
                    .setMessageId(messageId)
                    .build();

            ConfirmPendingMessage confirm = createMockConfirmMessage("REF-" + i, BookingState.CONFIRM);
            bookingConfirmGrpcClient.invoke(event, mock(MetaData.class), "receipt-" + i, confirm);
        }

        // Verify all messages were sent
        verify(requestObserver, times(5)).onNext(any());
    }

    @Test
    void shouldCreateObserversWithCorrectConfiguration() {
        try (MockedStatic<PublisherInitializer> mockedStatic = mockStatic(PublisherInitializer.class)) {
            mockedStatic.when(PublisherInitializer::getPublisherInitSingleton).thenReturn(publisherInitializer);
            when(publisherInitializer.getAsyncStub()).thenReturn(asyncStub);
            when(publisherInitializer.getBlockingStub()).thenReturn(blockingStub);

            // Mock the stub chain
            PublisherGrpc.PublisherStub stubWithCredentials = mock(PublisherGrpc.PublisherStub.class);
            PublisherGrpc.PublisherStub stubWithCompression = mock(PublisherGrpc.PublisherStub.class);

            when(asyncStub.withCallCredentials(authCredentials)).thenReturn(stubWithCredentials);
            when(stubWithCredentials.withCompression("gzip")).thenReturn(stubWithCompression);
            when(stubWithCompression.publishBookingConfirmationMicroBatch(any())).thenReturn(requestObserver);

            // Execute
            bookingConfirmGrpcClient = new BookingConfirmGrpcClient(
                    bkConfirmProtobufTransformer,
                    authCredentials,
                    sqsClient,
                    configuration,
                    eventLogHandler
            );

            // Verify credentials and compression were set
            verify(asyncStub, times(1)).withCallCredentials(authCredentials);
            verify(stubWithCredentials, times(1)).withCompression("gzip");
            verify(stubWithCompression, times(1)).publishBookingConfirmationMicroBatch(any(ResponseObserver.class));
        }
    }

    @Test
    void shouldHandleMultipleResetStreamCalls() {
        setupClientForInvokeTesting();

        // Setup successful ping
        PingAck successAck = PingAck.newBuilder()
                .setErrorCode(PingAck.ErrorCode.OK)
                .build();

        PublisherGrpc.PublisherBlockingStub blockingStubWithCredentials = mock(PublisherGrpc.PublisherBlockingStub.class);
        when(blockingStub.withCallCredentials(any())).thenReturn(blockingStubWithCredentials);
        when(blockingStubWithCredentials.ping(any())).thenReturn(successAck);

        // Execute multiple resets
        bookingConfirmGrpcClient.resetStream();
        bookingConfirmGrpcClient.handleStreamTermination();

        bookingConfirmGrpcClient.resetStream();
        bookingConfirmGrpcClient.handleStreamTermination();

        // Verify onCompleted was called twice
        verify(requestObserver, times(2)).onCompleted();
    }

    @Test
    void shouldLogConfirmationMessageDetails() {
        setupClientForInvokeTesting();

        // Setup with specific message content
        BookingConfirmationChangeEvent event = BookingConfirmationChangeEvent.newBuilder()
                .setMessageId("detailed-confirm-msg-123")
                .build();

        ConfirmPendingMessage confirmMessage = createMockConfirmMessage("DETAILED-REF", BookingState.CONFIRM);

        // Execute - this should log message details
        bookingConfirmGrpcClient.invoke(event, mock(MetaData.class), "receipt-detailed", confirmMessage);

        // Verify message was sent
        verify(requestObserver, times(1)).onNext(event);
    }

    @Test
    void shouldHandlePingWithDifferentErrorCodes() {
        setupClientForInvokeTesting();

        // Test UNAVAILABLE error code
        PingAck unavailableAck = PingAck.newBuilder()
                .setErrorCode(PingAck.ErrorCode.UNAVAILABLE)
                .setError("Service unavailable")
                .build();

        PingAck successAck = PingAck.newBuilder()
                .setErrorCode(PingAck.ErrorCode.OK)
                .build();

        PublisherGrpc.PublisherBlockingStub blockingStubWithCredentials = mock(PublisherGrpc.PublisherBlockingStub.class);
        when(blockingStub.withCallCredentials(any())).thenReturn(blockingStubWithCredentials);
        when(blockingStubWithCredentials.ping(any()))
                .thenReturn(unavailableAck)
                .thenReturn(successAck);

        try (MockedStatic<PublisherInitializer> mockedStatic = mockStatic(PublisherInitializer.class)) {
            mockedStatic.when(PublisherInitializer::getPublisherInitSingleton).thenReturn(publisherInitializer);
            when(publisherInitializer.initializeChannel(any())).thenReturn(managedChannel);
            when(publisherInitializer.initAsyncStub(any())).thenReturn(asyncStub);
            when(publisherInitializer.initBlockingStub(any())).thenReturn(blockingStub);

            bookingConfirmGrpcClient.resetStream();

            Thread testThread = new Thread(() -> {
                bookingConfirmGrpcClient.handleStreamTermination();
            });
            testThread.start();
            try {
                testThread.join(10000);
            } catch (InterruptedException e) {
                fail("Test interrupted");
            }

            verify(blockingStubWithCredentials, atLeast(2)).ping(any());
        }
    }

    @Test
    void shouldRecreateChannelAndStubsAfterPingFailure() throws InterruptedException {
        setupClientForInvokeTesting();

        PingAck failAck = PingAck.newBuilder()
                .setErrorCode(PingAck.ErrorCode.INVALID_ARGUMENT)
                .build();

        PingAck successAck = PingAck.newBuilder()
                .setErrorCode(PingAck.ErrorCode.OK)
                .build();

        PublisherGrpc.PublisherBlockingStub blockingStubWithCredentials = mock(PublisherGrpc.PublisherBlockingStub.class);
        when(blockingStub.withCallCredentials(any())).thenReturn(blockingStubWithCredentials);
        when(blockingStubWithCredentials.ping(any()))
                .thenReturn(failAck)
                .thenReturn(successAck);

        try (MockedStatic<PublisherInitializer> mockedStatic = mockStatic(PublisherInitializer.class)) {
            mockedStatic.when(PublisherInitializer::getPublisherInitSingleton).thenReturn(publisherInitializer);
            when(publisherInitializer.initializeChannel(configuration)).thenReturn(managedChannel);
            when(publisherInitializer.initAsyncStub(managedChannel)).thenReturn(asyncStub);
            when(publisherInitializer.initBlockingStub(managedChannel)).thenReturn(blockingStub);

            bookingConfirmGrpcClient.resetStream();

            Thread testThread = new Thread(() -> {
                bookingConfirmGrpcClient.handleStreamTermination();
            });
            testThread.start();
            testThread.join(10000);

            // Verify channel was reinitialized
            verify(publisherInitializer, atLeast(1)).initializeChannel(configuration);
            verify(publisherInitializer, atLeast(1)).initAsyncStub(managedChannel);
            verify(publisherInitializer, atLeast(1)).initBlockingStub(managedChannel);
        }
    }

    // Helper methods

    private void setupClientForInvokeTesting() {
        try (MockedStatic<PublisherInitializer> mockedStatic = mockStatic(PublisherInitializer.class)) {
            mockedStatic.when(PublisherInitializer::getPublisherInitSingleton).thenReturn(publisherInitializer);
            when(publisherInitializer.getAsyncStub()).thenReturn(asyncStub);
            when(publisherInitializer.getBlockingStub()).thenReturn(blockingStub);

            // Mock the stub chain
            PublisherGrpc.PublisherStub stubWithCredentials = mock(PublisherGrpc.PublisherStub.class);
            PublisherGrpc.PublisherStub stubWithCompression = mock(PublisherGrpc.PublisherStub.class);

            when(asyncStub.withCallCredentials(any())).thenReturn(stubWithCredentials);
            when(stubWithCredentials.withCompression(eq("gzip"))).thenReturn(stubWithCompression);
            when(stubWithCompression.publishBookingConfirmationMicroBatch(any())).thenReturn(requestObserver);

            bookingConfirmGrpcClient = new BookingConfirmGrpcClient(
                    bkConfirmProtobufTransformer,
                    authCredentials,
                    sqsClient,
                    configuration,
                    eventLogHandler
            );
        }
    }

    private ConfirmPendingMessage createMockConfirmMessage(String inttraRef, BookingState state) {
        ConfirmPendingMessage confirmMessage = mock(ConfirmPendingMessage.class);
        when(confirmMessage.getInttraReference()).thenReturn(inttraRef);
        when(confirmMessage.getBookingState()).thenReturn(state);
        return confirmMessage;
    }

    private void invokeWithState(BookingState state) {
        BookingConfirmationChangeEvent event = BookingConfirmationChangeEvent.newBuilder()
                .setMessageId("confirm-msg-" + state.name())
                .build();

        ConfirmPendingMessage confirm = createMockConfirmMessage("REF-" + state.name(), state);
        bookingConfirmGrpcClient.invoke(event, mock(MetaData.class), "receipt-" + state.name(), confirm);
    }
}
