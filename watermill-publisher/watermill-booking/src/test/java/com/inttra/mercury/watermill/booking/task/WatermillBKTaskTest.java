package com.inttra.mercury.watermill.booking.task;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.watermill.booking.config.WatermillBookingConfig;
import com.inttra.mercury.watermill.booking.grpc.BookingConfirmGrpcClient;
import com.inttra.mercury.watermill.booking.grpc.booking.BookingGrpcClient;
import com.inttra.mercury.watermill.booking.transformer.BKConfirmProtobufTransformer;
import com.inttra.mercury.watermill.booking.transformer.bookingtransformer.BKProtobufTransformer;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import com.inttra.mercury.watermill.commons.logging.EventLogHandler;
import com.inttra.mercury.watermill.commons.s3.WorkspaceService;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;

/**
 * Unit tests for WatermillBKTask class.
 * Covers key methods and scenarios including message processing, transformations, and error handling.
 */
@ExtendWith(MockitoExtension.class)
class WatermillBKTaskTest {

    @Mock
    private WorkspaceService workspaceService;

    @Mock
    private BKConfirmProtobufTransformer transformer;

    @Mock
    private SQSClient sqsClient;

    @Mock
    private WatermillBookingConfig configuration;

    @Mock
    private SQSConfig sqsPickupConfig;

    @Mock
    private BookingConfirmGrpcClient grpcClient;

    @Mock
    private BookingGrpcClient bookingGrpcClient;

    @Mock
    private EventLogHandler eventLogHandler;

    @Mock
    private BKProtobufTransformer bkProtobufTransformer;

    private WatermillBKTask watermillBKTask;

    @BeforeEach
    void setUp() {
        lenient().when(configuration.getSqsPickupConfig()).thenReturn(sqsPickupConfig);
        lenient().when(sqsPickupConfig.getQueueUrl()).thenReturn("test-queue-url");

        watermillBKTask = new WatermillBKTask(
                workspaceService,
                transformer,
                sqsClient,
                grpcClient,
                configuration,
                eventLogHandler,
                bookingGrpcClient,
                bkProtobufTransformer
        );
    }

    @Test
    void shouldInitializeWithAllDependencies() {
        assertNotNull(watermillBKTask);
    }

    @Test
    void shouldHandleStreamTerminationOnExecution() throws IOException {
        // Setup
        String queueUrl = "test-queue";
        List<Message> messages = Collections.emptyList();

        // Execute
        watermillBKTask.execute(messages, queueUrl);

        // Verify - handleStreamTermination should be called for both clients
        verify(grpcClient, times(1)).handleStreamTermination();
        verify(bookingGrpcClient, times(1)).handleStreamTermination();
        verify(workspaceService, never()).getContent(anyString(), anyString(), any());
    }

    @Test
    void shouldThrowRuntimeExceptionWhenS3AccessFails() throws Exception {
        // Setup
        String queueUrl = "test-queue";
        Message message = createMessage("workflow-007", "bucket-007", "file-007.json", "receipt-007");
        List<Message> messages = Collections.singletonList(message);

        when(workspaceService.getContent(eq("bucket-007"), eq("file-007.json"), eq(StandardCharsets.ISO_8859_1)))
                .thenThrow(new RuntimeException("S3 access error"));

        // Execute and verify exception is thrown
        assertThrows(RuntimeException.class, () -> {
            watermillBKTask.execute(messages, queueUrl);
        });

        // Verify
        verify(grpcClient, times(1)).handleStreamTermination();
        verify(bookingGrpcClient, times(1)).handleStreamTermination();
        verify(workspaceService, times(1)).getContent(eq("bucket-007"), eq("file-007.json"), eq(StandardCharsets.ISO_8859_1));
        verify(sqsClient, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    void shouldHandleJsonParsingExceptionAndDeleteMessage() throws Exception {
        // Setup
        String queueUrl = "test-queue";
        Message message = createMessage("workflow-006", "bucket-006", "file-006.json", "receipt-006");
        List<Message> messages = Collections.singletonList(message);

        String invalidFileContent = "{ invalid json }";

        when(workspaceService.getContent(eq("bucket-006"), eq("file-006.json"), eq(StandardCharsets.ISO_8859_1)))
                .thenReturn(invalidFileContent);

        // Execute
        watermillBKTask.execute(messages, queueUrl);

        // Verify - message should be deleted and error logged
        verify(grpcClient, times(1)).handleStreamTermination();
        verify(bookingGrpcClient, times(1)).handleStreamTermination();
        verify(workspaceService, times(1)).getContent(eq("bucket-006"), eq("file-006.json"), eq(StandardCharsets.ISO_8859_1));
        verify(sqsClient, times(1)).deleteMessage(eq("test-queue-url"), eq("receipt-006"));
        verify(eventLogHandler, times(1)).logEvent(any(MetaData.class), anyString(), eq("watermill-publisher-booking"), eq(false), any(HashMap.class), any(Exception.class));
    }

    // Helper methods

    private Message createMessage(String workflowId, String bucket, String fileName, String receiptHandle) {
        Message message = new Message();
        String body = String.format(
                "{\"workflowId\":\"%s\",\"bucket\":\"%s\",\"fileName\":\"%s\",\"notificationParties\":[],\"externalIdentifiers\":{}}",
                workflowId, bucket, fileName
        );
        message.setBody(body);
        message.setReceiptHandle(receiptHandle);
        return message;
    }
}
