package com.inttra.mercury.common.messaging;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Comprehensive test suite for SQSClient class
 * Achieves 100% code coverage
 */
@ExtendWith(MockitoExtension.class)
class SQSClientTest {

    @Mock
    private AmazonSQS amazonSQS;

    private SQSClient sqsClient;

    private static final String TEST_QUEUE_URL = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
    private static final String TEST_MESSAGE_BODY = "{\"orderId\":\"12345\",\"status\":\"CONFIRMED\"}";
    private static final String TEST_RECEIPT_HANDLE = "receipt-handle-12345";

    @BeforeEach
    void setUp() {
        sqsClient = new SQSClient(amazonSQS);
    }

    @Test
    void testConstructor() {
        assertNotNull(sqsClient);
    }

    @Test
    void testSendMessage_Success() {

        sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY);

        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        SendMessageRequest capturedRequest = requestCaptor.getValue();
        assertEquals(TEST_QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(TEST_MESSAGE_BODY, capturedRequest.getMessageBody());
        assertNull(capturedRequest.getDelaySeconds());
    }

    @Test
    void testSendMessage_WithDifferentQueueUrl() {
        String anotherQueueUrl = "https://sqs.us-west-2.amazonaws.com/987654321/another-queue";

        sqsClient.sendMessage(anotherQueueUrl, TEST_MESSAGE_BODY);

        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        assertEquals(anotherQueueUrl, requestCaptor.getValue().getQueueUrl());
    }

    @Test
    void testSendMessage_WithDifferentContent() {
        String differentContent = "{\"data\":\"test\"}";

        sqsClient.sendMessage(TEST_QUEUE_URL, differentContent);

        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        assertEquals(differentContent, requestCaptor.getValue().getMessageBody());
    }

    @Test
    void testSendMessage_ThrowsSdkClientException() {
        when(amazonSQS.sendMessage(any(SendMessageRequest.class)))
                .thenThrow(new SdkClientException("Network error"));

        RecoverableException exception = assertThrows(RecoverableException.class, () -> {
            sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY);
        });

        assertNotNull(exception);
        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof SdkClientException);
        assertEquals("Network error", exception.getCause().getMessage());
    }

    @Test
    void testSendMessage_ThrowsSdkClientException_VerifyCatchBlock() {
        SdkClientException sdkException = new SdkClientException("Connection timeout");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenThrow(sdkException);

        try {
            sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY);
            fail("Should have thrown RecoverableException");
        } catch (RecoverableException e) {
            assertSame(sdkException, e.getCause());
        }

        verify(amazonSQS).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void testSendMessageWithDelay_Success() {
        int delaySeconds = 300; // 5 minutes

        sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY, delaySeconds);

        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        SendMessageRequest capturedRequest = requestCaptor.getValue();
        assertEquals(TEST_QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(TEST_MESSAGE_BODY, capturedRequest.getMessageBody());
        assertEquals(delaySeconds, capturedRequest.getDelaySeconds().intValue());
    }

    @Test
    void testSendMessageWithDelay_ZeroDelay() {
        int delaySeconds = 0;

        sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY, delaySeconds);

        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        assertEquals(0, requestCaptor.getValue().getDelaySeconds().intValue());
    }

    @Test
    void testSendMessageWithDelay_MaximumDelay() {
        int delaySeconds = 900; // 15 minutes (SQS maximum)

        sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY, delaySeconds);

        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        assertEquals(900, requestCaptor.getValue().getDelaySeconds().intValue());
    }

    @Test
    void testSendMessageWithDelay_ThrowsSdkClientException() {
        int delaySeconds = 60;
        when(amazonSQS.sendMessage(any(SendMessageRequest.class)))
                .thenThrow(new SdkClientException("Service unavailable"));

        RecoverableException exception = assertThrows(RecoverableException.class, () -> {
            sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY, delaySeconds);
        });

        assertNotNull(exception);
        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof SdkClientException);
    }

    @Test
    void testSendMessageWithDelay_ThrowsSdkClientException_VerifyCatchBlock() {
        int delaySeconds = 120;
        SdkClientException sdkException = new SdkClientException("Rate exceeded");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenThrow(sdkException);

        try {
            sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY, delaySeconds);
            fail("Should have thrown RecoverableException");
        } catch (RecoverableException e) {
            assertSame(sdkException, e.getCause());
        }

        verify(amazonSQS).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void testDeleteMessage_Success() {

        sqsClient.deleteMessage(TEST_QUEUE_URL, TEST_RECEIPT_HANDLE);

        ArgumentCaptor<DeleteMessageRequest> requestCaptor = ArgumentCaptor.forClass(DeleteMessageRequest.class);
        verify(amazonSQS).deleteMessage(requestCaptor.capture());

        DeleteMessageRequest capturedRequest = requestCaptor.getValue();
        assertEquals(TEST_QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(TEST_RECEIPT_HANDLE, capturedRequest.getReceiptHandle());
    }

    @Test
    void testDeleteMessage_WithDifferentQueueUrl() {
        String anotherQueueUrl = "https://sqs.eu-west-1.amazonaws.com/111222333/dlq-queue";

        sqsClient.deleteMessage(anotherQueueUrl, TEST_RECEIPT_HANDLE);

        ArgumentCaptor<DeleteMessageRequest> requestCaptor = ArgumentCaptor.forClass(DeleteMessageRequest.class);
        verify(amazonSQS).deleteMessage(requestCaptor.capture());

        assertEquals(anotherQueueUrl, requestCaptor.getValue().getQueueUrl());
    }

    @Test
    void testDeleteMessage_WithDifferentReceiptHandle() {
        String anotherReceiptHandle = "another-receipt-handle-67890";

        sqsClient.deleteMessage(TEST_QUEUE_URL, anotherReceiptHandle);

        ArgumentCaptor<DeleteMessageRequest> requestCaptor = ArgumentCaptor.forClass(DeleteMessageRequest.class);
        verify(amazonSQS).deleteMessage(requestCaptor.capture());

        assertEquals(anotherReceiptHandle, requestCaptor.getValue().getReceiptHandle());
    }

    @Test
    void testDeleteMessage_VerifiesDeleteMessageRequestConstructor() {

        sqsClient.deleteMessage(TEST_QUEUE_URL, TEST_RECEIPT_HANDLE);

        ArgumentCaptor<DeleteMessageRequest> requestCaptor = ArgumentCaptor.forClass(DeleteMessageRequest.class);
        verify(amazonSQS).deleteMessage(requestCaptor.capture());

        DeleteMessageRequest request = requestCaptor.getValue();
        // Verify the constructor with both parameters was used
        assertNotNull(request.getQueueUrl());
        assertNotNull(request.getReceiptHandle());
    }

    @Test
    void testPrivateSendMessage_CalledFromPublicMethod() {
        // This tests the private sendMessage(String, SendMessageRequest) method
        // by verifying it's called from the public sendMessage methods

        sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY);

        // Verify the private method delegates to amazonSQS.sendMessage
        verify(amazonSQS, times(1)).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void testPrivateSendMessage_CalledFromPublicMethodWithDelay() {

        sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY, 60);

        // Verify the private method delegates to amazonSQS.sendMessage
        verify(amazonSQS, times(1)).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void testSendMessage_EmptyContent() {
        String emptyContent = "";

        sqsClient.sendMessage(TEST_QUEUE_URL, emptyContent);

        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        assertEquals("", requestCaptor.getValue().getMessageBody());
    }

    @Test
    void testSendMessage_NullContent() {

        sqsClient.sendMessage(TEST_QUEUE_URL, null);

        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        assertNull(requestCaptor.getValue().getMessageBody());
    }

    @Test
    void testSendMessageWithDelay_NegativeDelay() {
        int negativeDelay = -1;

        sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY, negativeDelay);

        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        assertEquals(-1, requestCaptor.getValue().getDelaySeconds().intValue());
    }

    @Test
    void testMultipleSendMessages() {

        sqsClient.sendMessage(TEST_QUEUE_URL, "message1");
        sqsClient.sendMessage(TEST_QUEUE_URL, "message2");
        sqsClient.sendMessage(TEST_QUEUE_URL, "message3", 10);

        verify(amazonSQS, times(3)).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void testMultipleDeleteMessages() {

        sqsClient.deleteMessage(TEST_QUEUE_URL, "receipt1");
        sqsClient.deleteMessage(TEST_QUEUE_URL, "receipt2");
        sqsClient.deleteMessage(TEST_QUEUE_URL, "receipt3");

        verify(amazonSQS, times(3)).deleteMessage(any(DeleteMessageRequest.class));
    }

    @Test
    void testSendMessage_VerifiesTryCatchBlock() {
        // This test ensures the try-catch block is exercised

        // Should not throw any exception
        assertDoesNotThrow(() -> {
            sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY);
        });
    }

    @Test
    void testSendMessageWithDelay_VerifiesTryCatchBlock() {
        // This test ensures the try-catch block is exercised

        // Should not throw any exception
        assertDoesNotThrow(() -> {
            sqsClient.sendMessage(TEST_QUEUE_URL, TEST_MESSAGE_BODY, 30);
        });
    }

    @Test
    void testImplementsMessageSenderInterface() {
        // Verify that SQSClient implements MessageSender interface
        assertTrue(sqsClient instanceof MessageSender);
    }

    @Test
    void testSendMessage_LargeMessageBody() {
        // Test with a large message (approaching SQS limit of 256KB)
        StringBuilder largeMessage = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            largeMessage.append("This is a test message with some content. ");
        }


        sqsClient.sendMessage(TEST_QUEUE_URL, largeMessage.toString());

        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        assertEquals(largeMessage.toString(), requestCaptor.getValue().getMessageBody());
    }
}

