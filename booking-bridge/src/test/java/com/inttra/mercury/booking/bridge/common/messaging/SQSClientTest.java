package com.inttra.mercury.booking.bridge.common.messaging;

import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.cloudsdk.messaging.model.ReceiveMessageOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for SQSClient using cloud-sdk-api.
 * Migrated from AWS SDK 1.x to cloud-sdk-aws.
 */
class SQSClientTest {

    private MessagingClient<String> mockMessagingClient;
    private SQSClient sqsClient;

    @BeforeEach
    void setUp() {
        mockMessagingClient = mock(MessagingClient.class);
        sqsClient = new SQSClient(mockMessagingClient);
    }

    @Test
    void sendMessage_success() {
        String target = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
        String content = "test message";

        sqsClient.sendMessage(target, content);

        verify(mockMessagingClient).sendMessage(eq(target), eq(content));
    }

    @Test
    void sendMessage_exception_wrapsAndThrows() {
        String target = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
        String content = "test message";

        RuntimeException exception = new RuntimeException("Service unavailable");
        doThrow(exception).when(mockMessagingClient).sendMessage(anyString(), anyString());

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> sqsClient.sendMessage(target, content));
        assertEquals("Sending failed to " + target + ": Service unavailable", thrown.getMessage());
        assertEquals(exception, thrown.getCause());
    }

    @Test
    void deleteMessage_success() {
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
        String receiptHandle = "receipt-handle-123";

        sqsClient.deleteMessage(queueUrl, receiptHandle);

        verify(mockMessagingClient).deleteMessage(eq(queueUrl), eq(receiptHandle));
    }

    @Test
    void receiveMessage_success() {
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
        
        List<QueueMessage<String>> mockMessages = Collections.emptyList();
        when(mockMessagingClient.receiveMessages(any(ReceiveMessageOptions.class))).thenReturn(mockMessages);

        List<QueueMessage<String>> actual = sqsClient.receiveMessage(queueUrl, 10, 5);

        assertNotNull(actual);
        assertEquals(0, actual.size());
        verify(mockMessagingClient).receiveMessages(any(ReceiveMessageOptions.class));
    }
}
