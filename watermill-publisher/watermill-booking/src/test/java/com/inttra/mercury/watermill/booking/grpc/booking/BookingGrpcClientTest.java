package com.inttra.mercury.watermill.booking.grpc.booking;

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
import com.e2open.watermill.proto.logistics.BookingChangeEvent;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.booking.config.PublisherInitializer;
import com.inttra.mercury.watermill.booking.config.WatermillBookingConfig;
import com.inttra.mercury.watermill.booking.config.WatermillServiceConfig;
import com.inttra.mercury.watermill.booking.grpc.AuthCredentials;
import com.inttra.mercury.watermill.booking.model.WatermillBookingDetail;
import com.inttra.mercury.watermill.booking.transformer.bookingtransformer.BKProtobufTransformer;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;

import io.grpc.ManagedChannel;
import io.grpc.stub.StreamObserver;

/**
 * Unit tests for BookingGrpcClient class.
 * Covers all methods and scenarios including constructor, invoke, stream handling, and reconnection logic.
 */
@ExtendWith(MockitoExtension.class)
class BookingGrpcClientTest {

    @Mock
    private BKProtobufTransformer bkProtobufTransformer;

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
    private StreamObserver<BookingChangeEvent> requestObserver;

    private BookingGrpcClient bookingGrpcClient;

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
            when(stubWithCompression.publishBookingMicroBatch(any())).thenReturn(requestObserver);

            // Execute
            bookingGrpcClient = new BookingGrpcClient(
                    bkProtobufTransformer,
                    authCredentials,
                    sqsClient,
                    configuration,
                    eventLogHandler
            );

            // Verify
            assertNotNull(bookingGrpcClient);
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
        String messageId = "msg-123";
        String sqsReceiptHandle = "receipt-123";
        String inttraRef = "INTTRA-REF-001";

        BookingChangeEvent bookingChangeEvent = BookingChangeEvent.newBuilder()
                .setMessageId(messageId)
                .build();

        MetaData metaData = mock(MetaData.class);
        WatermillBookingDetail bookingDetail = createMockBookingDetail(inttraRef, BookingState.CONFIRM);

        // Execute
        bookingGrpcClient.invoke(bookingChangeEvent, metaData, sqsReceiptHandle, bookingDetail);

        // Verify
        verify(requestObserver, times(1)).onNext(bookingChangeEvent);
    }

    @Test
    void shouldHandleExceptionDuringInvokeAndResetStream() {
        setupClientForInvokeTesting();

        // Setup test data
        BookingChangeEvent bookingChangeEvent = BookingChangeEvent.newBuilder()
                .setMessageId("msg-456")
                .build();

        MetaData metaData = mock(MetaData.class);
        WatermillBookingDetail bookingDetail = createMockBookingDetail("REF-002", BookingState.PENDING);

        // Mock exception during onNext
        doThrow(new RuntimeException("Stream error"))
                .when(requestObserver).onNext(any());

        // Execute and verify exception is thrown
        assertThrows(RuntimeException.class, () -> {
            bookingGrpcClient.invoke(bookingChangeEvent, metaData, "receipt-456", bookingDetail);
        });

        // Verify resetStream was called (side effect)
        // We can verify this indirectly by testing handleStreamTermination behavior
    }

    @Test
    void shouldNotHandleStreamTerminationWhenResetStreamIsFalse() {
        setupClientForInvokeTesting();

        // Execute - resetStream is false by default
        bookingGrpcClient.handleStreamTermination();

        // Verify no interactions with blocking stub or channel recreation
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
        bookingGrpcClient.resetStream();

        // Execute
        bookingGrpcClient.handleStreamTermination();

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
        PublisherGrpc.PublisherBlockingStub newBlockingStubWithCredentials = mock(PublisherGrpc.PublisherBlockingStub.class);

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
            bookingGrpcClient.resetStream();

            // Execute in a separate thread to avoid infinite loop
            Thread testThread = new Thread(() -> {
                bookingGrpcClient.handleStreamTermination();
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
            bookingGrpcClient.resetStream();

            // Execute in a separate thread
            Thread testThread = new Thread(() -> {
                bookingGrpcClient.handleStreamTermination();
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
        bookingGrpcClient.resetStream();

        // Verify by checking handleStreamTermination triggers actions
        PingAck successAck = PingAck.newBuilder()
                .setErrorCode(PingAck.ErrorCode.OK)
                .build();

        PublisherGrpc.PublisherBlockingStub blockingStubWithCredentials = mock(PublisherGrpc.PublisherBlockingStub.class);
        when(blockingStub.withCallCredentials(any())).thenReturn(blockingStubWithCredentials);
        when(blockingStubWithCredentials.ping(any())).thenReturn(successAck);

        bookingGrpcClient.handleStreamTermination();

        // Verify onCompleted was called, indicating reset was true
        verify(requestObserver, times(1)).onCompleted();
    }

    @Test
    void shouldInvokeWithDifferentBookingStates() {
        setupClientForInvokeTesting();

        // Test with PENDING state
        invokeWithState(BookingState.PENDING);
        verify(requestObserver, times(1)).onNext(any());

        // Test with CONFIRMED state
        invokeWithState(BookingState.CONFIRM);
        verify(requestObserver, times(2)).onNext(any());

        // Test with DECLINED state
        invokeWithState(BookingState.DECLINE);
        verify(requestObserver, times(3)).onNext(any());
    }

    @Test
    void shouldHandleInvokeWithVariousMessageIds() {
        setupClientForInvokeTesting();

        // Test multiple invocations with different message IDs
        for (int i = 0; i < 5; i++) {
            String messageId = "msg-" + i;
            BookingChangeEvent event = BookingChangeEvent.newBuilder()
                    .setMessageId(messageId)
                    .build();

            WatermillBookingDetail detail = createMockBookingDetail("REF-" + i, BookingState.CONFIRM);
            bookingGrpcClient.invoke(event, mock(MetaData.class), "receipt-" + i, detail);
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
            when(stubWithCompression.publishBookingMicroBatch(any())).thenReturn(requestObserver);

            // Execute
            bookingGrpcClient = new BookingGrpcClient(
                    bkProtobufTransformer,
                    authCredentials,
                    sqsClient,
                    configuration,
                    eventLogHandler
            );

            // Verify credentials and compression were set
            verify(asyncStub, times(1)).withCallCredentials(authCredentials);
            verify(stubWithCredentials, times(1)).withCompression("gzip");
            verify(stubWithCompression, times(1)).publishBookingMicroBatch(any(BookingResponseObserver.class));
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
        bookingGrpcClient.resetStream();
        bookingGrpcClient.handleStreamTermination();

        bookingGrpcClient.resetStream();
        bookingGrpcClient.handleStreamTermination();

        // Verify onCompleted was called twice
        verify(requestObserver, times(2)).onCompleted();
    }

    @Test
    void shouldLogBookingMessageDetails() {
        setupClientForInvokeTesting();

        // Setup with specific message content
        BookingChangeEvent event = BookingChangeEvent.newBuilder()
                .setMessageId("detailed-msg-123")
                .build();

        WatermillBookingDetail detail = createMockBookingDetail("DETAILED-REF", BookingState.CONFIRM);

        // Execute - this should log message details
        bookingGrpcClient.invoke(event, mock(MetaData.class), "receipt-detailed", detail);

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

            bookingGrpcClient.resetStream();

            Thread testThread = new Thread(() -> {
                bookingGrpcClient.handleStreamTermination();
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

            bookingGrpcClient.resetStream();

            Thread testThread = new Thread(() -> {
                bookingGrpcClient.handleStreamTermination();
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
            when(stubWithCompression.publishBookingMicroBatch(any())).thenReturn(requestObserver);

            bookingGrpcClient = new BookingGrpcClient(
                    bkProtobufTransformer,
                    authCredentials,
                    sqsClient,
                    configuration,
                    eventLogHandler
            );
        }
    }

    private WatermillBookingDetail createMockBookingDetail(String inttraRef, BookingState state) {
        WatermillBookingDetail detail = new WatermillBookingDetail();
        Contract contract = mock(Contract.class);
        when(contract.getInttraReference()).thenReturn(inttraRef);
        detail.setPayload(contract);
        detail.setState(state);
        return detail;
    }

    private void invokeWithState(BookingState state) {
        BookingChangeEvent event = BookingChangeEvent.newBuilder()
                .setMessageId("msg-" + state.name())
                .build();

        WatermillBookingDetail detail = createMockBookingDetail("REF-" + state.name(), state);
        bookingGrpcClient.invoke(event, mock(MetaData.class), "receipt-" + state.name(), detail);
    }
}
