package com.inttra.mercury.oceanschedules.process.common.messaging;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.DeleteMessageResult;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.MessageAttributeValue;
import com.amazonaws.services.sqs.model.QueueAttributeName;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.amazonaws.services.sqs.model.SendMessageResult;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SQSClientTest {

    @Mock
    private AmazonSQS amazonSQS;

    private SQSClient sqsClient;

    private static final String QUEUE_URL = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
    private static final String MESSAGE_BODY = "{\"orderId\":\"12345\",\"status\":\"COMPLETED\"}";
    private static final String RECEIPT_HANDLE = "receipt-handle-123";

    @Before
    public void setUp() {
        sqsClient = new SQSClient(amazonSQS);
    }

    // ===== sendMessage(String target, String content) Tests =====

    @Test
    public void testSendMessage_TwoParameters_Success() {
        // Arrange
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY);

        // Assert
        verify(amazonSQS, times(1)).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    public void testSendMessage_TwoParameters_VerifyRequest() {
        // Arrange
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY);

        // Assert
        verify(amazonSQS).sendMessage(requestCaptor.capture());
        SendMessageRequest capturedRequest = requestCaptor.getValue();
        
        assertEquals(QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(MESSAGE_BODY, capturedRequest.getMessageBody());
        assertNull(capturedRequest.getDelaySeconds());
        assertTrue(capturedRequest.getMessageAttributes().isEmpty());
    }

    // ===== sendMessage(String target, String content, int delay) Tests =====

    @Test
    public void testSendMessage_WithDelay_Success() {
        // Arrange
        int delay = 60;
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY, delay);

        // Assert
        verify(amazonSQS).sendMessage(requestCaptor.capture());
        SendMessageRequest capturedRequest = requestCaptor.getValue();
        
        assertEquals(QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(MESSAGE_BODY, capturedRequest.getMessageBody());
        assertEquals(Integer.valueOf(delay), capturedRequest.getDelaySeconds());
    }

    @Test
    public void testSendMessage_WithZeroDelay() {
        // Arrange
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY, 0);

        // Assert
        verify(amazonSQS).sendMessage(requestCaptor.capture());
        assertEquals(Integer.valueOf(0), requestCaptor.getValue().getDelaySeconds());
    }

    @Test
    public void testSendMessage_WithMaxDelay() {
        // Arrange
        int maxDelay = 900; // 15 minutes - SQS max
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY, maxDelay);

        // Assert
        verify(amazonSQS).sendMessage(requestCaptor.capture());
        assertEquals(Integer.valueOf(maxDelay), requestCaptor.getValue().getDelaySeconds());
    }

    // ===== sendMessage(String target, String content, int delay, int failedAttempts) Tests =====

    @Test
    public void testSendMessage_WithDelayAndFailedAttempts_Success() {
        // Arrange
        int delay = 30;
        int failedAttempts = 3;
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY, delay, failedAttempts);

        // Assert
        verify(amazonSQS).sendMessage(requestCaptor.capture());
        SendMessageRequest capturedRequest = requestCaptor.getValue();
        
        assertEquals(QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(MESSAGE_BODY, capturedRequest.getMessageBody());
        assertEquals(Integer.valueOf(delay), capturedRequest.getDelaySeconds());
        
        Map<String, MessageAttributeValue> attributes = capturedRequest.getMessageAttributes();
        assertNotNull(attributes);
        assertTrue(attributes.containsKey("failedAttempts"));
        assertEquals("String", attributes.get("failedAttempts").getDataType());
        assertEquals("3", attributes.get("failedAttempts").getStringValue());
    }

    @Test
    public void testSendMessage_WithZeroFailedAttempts() {
        // Arrange
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY, 10, 0);

        // Assert
        verify(amazonSQS).sendMessage(requestCaptor.capture());
        MessageAttributeValue attribute = requestCaptor.getValue()
            .getMessageAttributes().get("failedAttempts");
        assertEquals("0", attribute.getStringValue());
    }

    @Test
    public void testSendMessage_WithHighFailedAttempts() {
        // Arrange
        int failedAttempts = 100;
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY, 10, failedAttempts);

        // Assert
        verify(amazonSQS).sendMessage(requestCaptor.capture());
        MessageAttributeValue attribute = requestCaptor.getValue()
            .getMessageAttributes().get("failedAttempts");
        assertEquals("100", attribute.getStringValue());
    }

    // ===== Exception Handling Tests =====

    @Test(expected = SdkClientException.class)
    public void testSendMessage_RetryableException_RethrowsException() {
        // Arrange - IOException cause makes it retryable
        SdkClientException retryableException = new SdkClientException("Service unavailable", 
            new IOException("Connection timeout"));
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenThrow(retryableException);

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY);

        // Assert - exception expected
    }

    @Test(expected = RuntimeException.class)
    public void testSendMessage_NonRetryableException_WrapsInRuntimeException() {
        // Arrange - Non-retryable exception
        SdkClientException nonRetryableException = new SdkClientException("Invalid request");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenThrow(nonRetryableException);

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY);

        // Assert - exception expected
    }

    @Test
    public void testSendMessage_NonRetryableException_ContainsProperMessage() {
        // Arrange
        SdkClientException nonRetryableException = new SdkClientException("Invalid request");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenThrow(nonRetryableException);

        // Act & Assert
        try {
            sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains("Sending failed to"));
            assertTrue(e.getMessage().contains(QUEUE_URL));
            assertEquals(nonRetryableException, e.getCause());
        }
    }

    @Test(expected = SdkClientException.class)
    public void testSendMessage_WithDelay_RetryableException() {
        // Arrange
        SdkClientException retryableException = new SdkClientException("Service unavailable", 
            new IOException("Connection timeout"));
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenThrow(retryableException);

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY, 30);

        // Assert - exception expected
    }

    @Test(expected = RuntimeException.class)
    public void testSendMessage_WithDelayAndAttempts_NonRetryableException() {
        // Arrange
        SdkClientException nonRetryableException = new SdkClientException("Invalid request");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenThrow(nonRetryableException);

        // Act
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY, 30, 5);

        // Assert - exception expected
    }

    // ===== deleteMessage Tests =====

    @Test
    public void testDeleteMessage_Success() {
        // Arrange
        ArgumentCaptor<DeleteMessageRequest> requestCaptor = ArgumentCaptor.forClass(DeleteMessageRequest.class);
        DeleteMessageResult result = new DeleteMessageResult();
        when(amazonSQS.deleteMessage(any(DeleteMessageRequest.class))).thenReturn(result);

        // Act
        sqsClient.deleteMessage(QUEUE_URL, RECEIPT_HANDLE);

        // Assert
        verify(amazonSQS).deleteMessage(requestCaptor.capture());
        DeleteMessageRequest capturedRequest = requestCaptor.getValue();
        
        assertEquals(QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(RECEIPT_HANDLE, capturedRequest.getReceiptHandle());
    }

    @Test
    public void testDeleteMessage_WithNullReceiptHandle() {
        // Arrange
        ArgumentCaptor<DeleteMessageRequest> requestCaptor = ArgumentCaptor.forClass(DeleteMessageRequest.class);
        DeleteMessageResult result = new DeleteMessageResult();
        when(amazonSQS.deleteMessage(any(DeleteMessageRequest.class))).thenReturn(result);

        // Act
        sqsClient.deleteMessage(QUEUE_URL, null);

        // Assert
        verify(amazonSQS).deleteMessage(requestCaptor.capture());
        assertNull(requestCaptor.getValue().getReceiptHandle());
    }

    @Test(expected = AmazonServiceException.class)
    public void testDeleteMessage_ThrowsException() {
        // Arrange
        when(amazonSQS.deleteMessage(any(DeleteMessageRequest.class)))
            .thenThrow(new AmazonServiceException("Message not found"));

        // Act
        sqsClient.deleteMessage(QUEUE_URL, RECEIPT_HANDLE);

        // Assert - exception expected
    }

    // ===== receiveMessage(ReceiveMessageRequest) Tests =====

    @Test
    public void testReceiveMessage_WithRequest_Success() {
        // Arrange
        ReceiveMessageRequest request = new ReceiveMessageRequest()
            .withQueueUrl(QUEUE_URL)
            .withMaxNumberOfMessages(5);
        
        ReceiveMessageResult expectedResult = new ReceiveMessageResult()
            .withMessages(createTestMessages(3));
        
        ArgumentCaptor<ReceiveMessageRequest> requestCaptor = ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        when(amazonSQS.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(expectedResult);

        // Act
        ReceiveMessageResult result = sqsClient.receiveMessage(request);

        // Assert
        verify(amazonSQS).receiveMessage(requestCaptor.capture());
        ReceiveMessageRequest capturedRequest = requestCaptor.getValue();
        
        assertEquals(expectedResult, result);
        assertTrue(capturedRequest.getMessageAttributeNames().contains("failedAttempts"));
    }

    @Test
    public void testReceiveMessage_WithRequest_AddsFailedAttemptsAttribute() {
        // Arrange
        ReceiveMessageRequest request = new ReceiveMessageRequest()
            .withQueueUrl(QUEUE_URL);
        
        ArgumentCaptor<ReceiveMessageRequest> requestCaptor = ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        when(amazonSQS.receiveMessage(any(ReceiveMessageRequest.class)))
            .thenReturn(new ReceiveMessageResult());

        // Act
        sqsClient.receiveMessage(request);

        // Assert
        verify(amazonSQS).receiveMessage(requestCaptor.capture());
        assertTrue(requestCaptor.getValue().getMessageAttributeNames().contains("failedAttempts"));
    }

    // ===== receiveMessage(String target, int maxMessages, int waitInSeconds) Tests =====

    @Test
    public void testReceiveMessage_ThreeParameters_Success() {
        // Arrange
        int maxMessages = 10;
        int waitTime = 20;
        List<Message> expectedMessages = createTestMessages(5);
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(expectedMessages);
        
        ArgumentCaptor<ReceiveMessageRequest> requestCaptor = ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        when(amazonSQS.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(result);

        // Act
        List<Message> messages = sqsClient.receiveMessage(QUEUE_URL, maxMessages, waitTime);

        // Assert
        verify(amazonSQS).receiveMessage(requestCaptor.capture());
        ReceiveMessageRequest capturedRequest = requestCaptor.getValue();
        
        assertEquals(QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(Integer.valueOf(maxMessages), capturedRequest.getMaxNumberOfMessages());
        assertEquals(Integer.valueOf(waitTime), capturedRequest.getWaitTimeSeconds());
        assertTrue(capturedRequest.getMessageAttributeNames().contains("failedAttempts"));
        assertTrue(capturedRequest.getAttributeNames().contains(QueueAttributeName.All.toString()));
        assertEquals(expectedMessages, messages);
    }

    @Test
    public void testReceiveMessage_ThreeParameters_WithOneMessage() {
        // Arrange
        List<Message> expectedMessages = createTestMessages(1);
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(expectedMessages);
        when(amazonSQS.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(result);

        // Act
        List<Message> messages = sqsClient.receiveMessage(QUEUE_URL, 1, 10);

        // Assert
        assertEquals(1, messages.size());
        assertEquals(expectedMessages, messages);
    }

    @Test
    public void testReceiveMessage_ThreeParameters_NoMessages() {
        // Arrange
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(amazonSQS.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(result);

        // Act
        List<Message> messages = sqsClient.receiveMessage(QUEUE_URL, 10, 20);

        // Assert
        assertTrue(messages.isEmpty());
    }

    @Test
    public void testReceiveMessage_ThreeParameters_NullResult() {
        // Arrange
        when(amazonSQS.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(null);

        // Act
        List<Message> messages = sqsClient.receiveMessage(QUEUE_URL, 10, 20);

        // Assert
        assertNotNull(messages);
        assertTrue(messages.isEmpty());
    }

    @Test
    public void testReceiveMessage_ThreeParameters_ResultWithNullMessages() {
        // Arrange
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages((java.util.Collection<Message>) null);
        when(amazonSQS.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(result);

        // Act
        List<Message> messages = sqsClient.receiveMessage(QUEUE_URL, 10, 20);

        // Assert
        assertNotNull(messages);
        assertTrue(messages.isEmpty());
    }

    @Test
    public void testReceiveMessage_ThreeParameters_WithZeroWaitTime() {
        // Arrange
        ArgumentCaptor<ReceiveMessageRequest> requestCaptor = ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        when(amazonSQS.receiveMessage(any(ReceiveMessageRequest.class)))
            .thenReturn(new ReceiveMessageResult().withMessages(Collections.emptyList()));

        // Act
        sqsClient.receiveMessage(QUEUE_URL, 5, 0);

        // Assert
        verify(amazonSQS).receiveMessage(requestCaptor.capture());
        assertEquals(Integer.valueOf(0), requestCaptor.getValue().getWaitTimeSeconds());
    }

    @Test
    public void testReceiveMessage_ThreeParameters_WithMaxWaitTime() {
        // Arrange
        int maxWaitTime = 20; // SQS max
        ArgumentCaptor<ReceiveMessageRequest> requestCaptor = ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        when(amazonSQS.receiveMessage(any(ReceiveMessageRequest.class)))
            .thenReturn(new ReceiveMessageResult().withMessages(Collections.emptyList()));

        // Act
        sqsClient.receiveMessage(QUEUE_URL, 10, maxWaitTime);

        // Assert
        verify(amazonSQS).receiveMessage(requestCaptor.capture());
        assertEquals(Integer.valueOf(maxWaitTime), requestCaptor.getValue().getWaitTimeSeconds());
    }

    // ===== Interface and Constructor Tests =====

    @Test
    public void testImplementsMessageSenderInterface() {
        // Assert
        assertTrue(sqsClient instanceof MessageSender);
    }

    @Test
    public void testConstructor_WithAmazonSQS() {
        // Arrange
        AmazonSQS mockSQS = mock(AmazonSQS.class);

        // Act
        SQSClient client = new SQSClient(mockSQS);

        // Assert
        assertNotNull(client);
    }

    // ===== Edge Case Tests =====

    @Test
    public void testSendMessage_WithEmptyMessageBody() {
        // Arrange
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, "");

        // Assert
        verify(amazonSQS).sendMessage(requestCaptor.capture());
        assertEquals("", requestCaptor.getValue().getMessageBody());
    }

    @Test
    public void testSendMessage_WithNullMessageBody() {
        // Arrange
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, null);

        // Assert
        verify(amazonSQS).sendMessage(requestCaptor.capture());
        assertNull(requestCaptor.getValue().getMessageBody());
    }

    @Test
    public void testSendMessage_MultipleCalls() {
        // Arrange
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, "message1");
        sqsClient.sendMessage(QUEUE_URL, "message2");
        sqsClient.sendMessage(QUEUE_URL, "message3");

        // Assert
        verify(amazonSQS, times(3)).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    public void testSendMessage_WithSpecialCharactersInMessage() {
        // Arrange
        String specialMessage = "{\"message\":\"Test with special chars: <>&\\\"'\"}";
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, specialMessage);

        // Assert
        verify(amazonSQS).sendMessage(requestCaptor.capture());
        assertEquals(specialMessage, requestCaptor.getValue().getMessageBody());
    }

    @Test
    public void testSendMessage_WithUnicodeCharacters() {
        // Arrange
        String unicodeMessage = "{\"message\":\"你好世界 🚀\"}";
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(new SendMessageResult());

        // Act
        sqsClient.sendMessage(QUEUE_URL, unicodeMessage);

        // Assert
        verify(amazonSQS).sendMessage(requestCaptor.capture());
        assertEquals(unicodeMessage, requestCaptor.getValue().getMessageBody());
    }

    // ===== Helper Methods =====

    private List<Message> createTestMessages(int count) {
        List<Message> messages = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Message message = new Message();
            message.setMessageId("msg-" + i);
            message.setReceiptHandle("receipt-" + i);
            message.setBody("{\"id\":" + i + "}");
            messages.add(message);
        }
        return messages;
    }
}
