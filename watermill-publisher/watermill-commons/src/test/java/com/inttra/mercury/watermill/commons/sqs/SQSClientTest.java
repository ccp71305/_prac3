package com.inttra.mercury.watermill.commons.sqs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.GetQueueAttributesRequest;
import com.amazonaws.services.sqs.model.GetQueueAttributesResult;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.amazonaws.services.sqs.model.SendMessageResult;

@ExtendWith(MockitoExtension.class)
class SQSClientTest {

    @Mock
    private AmazonSQS amazonSQS;

    private SQSClient sqsClient;

    private static final String QUEUE_URL = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
    private static final String MESSAGE_BODY = "Test message body";
    private static final String MESSAGE_RECEIPT_HANDLE = "AQEBwJnKyrHigUMZj6rYigCgxlaS3SLy0a...";

    @BeforeEach
    void setUp() {
        sqsClient = new SQSClient(amazonSQS);
    }

    @Test
    void shouldCreateSQSClientSuccessfully() {
        // When
        SQSClient client = new SQSClient(amazonSQS);

        // Then
        assertNotNull(client);
    }

    @Test
    void shouldSendMessageSuccessfully() {
        // Given
        SendMessageResult result = new SendMessageResult().withMessageId("msg-123");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(result);

        // When
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY);

        // Then
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        SendMessageRequest capturedRequest = requestCaptor.getValue();
        assertEquals(QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(MESSAGE_BODY, capturedRequest.getMessageBody());
    }

    @Test
    void shouldThrowRecoverableExceptionWhenSendMessageFails() {
        // Given
        SdkClientException sdkException = new SdkClientException("SQS send failed");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY));
        
        assertEquals(sdkException, exception.getCause());
        verify(amazonSQS).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void shouldSendMessageWithCorrectParameters() {
        // Given
        String queueUrl = "https://sqs.us-west-2.amazonaws.com/987654321/my-queue";
        String messageContent = "{\"orderId\":\"12345\",\"status\":\"SHIPPED\"}";
        
        SendMessageResult result = new SendMessageResult().withMessageId("msg-456");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(result);

        // When
        sqsClient.sendMessage(queueUrl, messageContent);

        // Then
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        SendMessageRequest capturedRequest = requestCaptor.getValue();
        assertEquals(queueUrl, capturedRequest.getQueueUrl());
        assertEquals(messageContent, capturedRequest.getMessageBody());
        assertNotNull(capturedRequest);
    }

    @Test
    void shouldDeleteMessageSuccessfully() {
        // When
        sqsClient.deleteMessage(QUEUE_URL, MESSAGE_RECEIPT_HANDLE);

        // Then
        ArgumentCaptor<DeleteMessageRequest> requestCaptor = ArgumentCaptor.forClass(DeleteMessageRequest.class);
        verify(amazonSQS).deleteMessage(requestCaptor.capture());

        DeleteMessageRequest capturedRequest = requestCaptor.getValue();
        assertEquals(QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(MESSAGE_RECEIPT_HANDLE, capturedRequest.getReceiptHandle());
    }

    @Test
    void shouldDeleteMessageWithDifferentHandles() {
        // Given
        String receiptHandle1 = "Handle1";
        String receiptHandle2 = "Handle2";

        // When
        sqsClient.deleteMessage(QUEUE_URL, receiptHandle1);
        sqsClient.deleteMessage(QUEUE_URL, receiptHandle2);

        // Then
        ArgumentCaptor<DeleteMessageRequest> requestCaptor = ArgumentCaptor.forClass(DeleteMessageRequest.class);
        verify(amazonSQS, times(2)).deleteMessage(requestCaptor.capture());

        assertEquals(2, requestCaptor.getAllValues().size());
        assertEquals(receiptHandle1, requestCaptor.getAllValues().get(0).getReceiptHandle());
        assertEquals(receiptHandle2, requestCaptor.getAllValues().get(1).getReceiptHandle());
    }

    @Test
    void shouldGetVisibilityTimeoutSuccessfully() {
        // Given
        Map<String, String> attributes = new HashMap<>();
        attributes.put("VisibilityTimeout", "30");
        
        GetQueueAttributesResult result = new GetQueueAttributesResult();
        result.setAttributes(attributes);
        
        when(amazonSQS.getQueueAttributes(any(GetQueueAttributesRequest.class))).thenReturn(result);

        // When
        long visibilityTimeout = sqsClient.getVisibilityTimeout(QUEUE_URL);

        // Then
        assertEquals(30L, visibilityTimeout);
        
        ArgumentCaptor<GetQueueAttributesRequest> requestCaptor = ArgumentCaptor.forClass(GetQueueAttributesRequest.class);
        verify(amazonSQS).getQueueAttributes(requestCaptor.capture());

        GetQueueAttributesRequest capturedRequest = requestCaptor.getValue();
        assertEquals(QUEUE_URL, capturedRequest.getQueueUrl());
        assertTrue(capturedRequest.getAttributeNames().contains("VisibilityTimeout"));
    }

    @Test
    void shouldGetVisibilityTimeoutWithDifferentValues() {
        // Given
        Map<String, String> attributes = new HashMap<>();
        attributes.put("VisibilityTimeout", "300");
        
        GetQueueAttributesResult result = new GetQueueAttributesResult();
        result.setAttributes(attributes);
        
        when(amazonSQS.getQueueAttributes(any(GetQueueAttributesRequest.class))).thenReturn(result);

        // When
        long visibilityTimeout = sqsClient.getVisibilityTimeout(QUEUE_URL);

        // Then
        assertEquals(300L, visibilityTimeout);
    }

    @Test
    void shouldGetVisibilityTimeoutWithZeroValue() {
        // Given
        Map<String, String> attributes = new HashMap<>();
        attributes.put("VisibilityTimeout", "0");
        
        GetQueueAttributesResult result = new GetQueueAttributesResult();
        result.setAttributes(attributes);
        
        when(amazonSQS.getQueueAttributes(any(GetQueueAttributesRequest.class))).thenReturn(result);

        // When
        long visibilityTimeout = sqsClient.getVisibilityTimeout(QUEUE_URL);

        // Then
        assertEquals(0L, visibilityTimeout);
    }

    @Test
    void shouldGetVisibilityTimeoutWithLargeValue() {
        // Given
        Map<String, String> attributes = new HashMap<>();
        attributes.put("VisibilityTimeout", "43200"); // 12 hours
        
        GetQueueAttributesResult result = new GetQueueAttributesResult();
        result.setAttributes(attributes);
        
        when(amazonSQS.getQueueAttributes(any(GetQueueAttributesRequest.class))).thenReturn(result);

        // When
        long visibilityTimeout = sqsClient.getVisibilityTimeout(QUEUE_URL);

        // Then
        assertEquals(43200L, visibilityTimeout);
    }

    @Test
    void shouldHandleEmptyMessageBody() {
        // Given
        String emptyMessage = "";
        SendMessageResult result = new SendMessageResult().withMessageId("msg-empty");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(result);

        // When
        sqsClient.sendMessage(QUEUE_URL, emptyMessage);

        // Then
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        SendMessageRequest capturedRequest = requestCaptor.getValue();
        assertEquals("", capturedRequest.getMessageBody());
    }

    @Test
    void shouldSendLargeMessage() {
        // Given
        StringBuilder largeMessage = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            largeMessage.append("This is a large message. ");
        }
        String messageContent = largeMessage.toString();
        
        SendMessageResult result = new SendMessageResult().withMessageId("msg-large");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(result);

        // When
        sqsClient.sendMessage(QUEUE_URL, messageContent);

        // Then
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        SendMessageRequest capturedRequest = requestCaptor.getValue();
        assertEquals(messageContent, capturedRequest.getMessageBody());
        assertTrue(capturedRequest.getMessageBody().length() > 10000);
    }

    @Test
    void shouldSendMessageWithSpecialCharacters() {
        // Given
        String specialMessage = "Special chars: ñáéíóú @#$%^&*() <xml>content</xml> {json:\"value\"}";
        SendMessageResult result = new SendMessageResult().withMessageId("msg-special");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(result);

        // When
        sqsClient.sendMessage(QUEUE_URL, specialMessage);

        // Then
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS).sendMessage(requestCaptor.capture());

        SendMessageRequest capturedRequest = requestCaptor.getValue();
        assertEquals(specialMessage, capturedRequest.getMessageBody());
    }

    @Test
    void shouldCallAmazonSQSExactlyOnceForSendMessage() {
        // Given
        SendMessageResult result = new SendMessageResult().withMessageId("msg-once");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(result);

        // When
        sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY);

        // Then
        verify(amazonSQS, times(1)).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void shouldCallAmazonSQSExactlyOnceForDeleteMessage() {
        // When
        sqsClient.deleteMessage(QUEUE_URL, MESSAGE_RECEIPT_HANDLE);

        // Then
        verify(amazonSQS, times(1)).deleteMessage(any(DeleteMessageRequest.class));
    }

    @Test
    void shouldCallAmazonSQSExactlyOnceForGetVisibilityTimeout() {
        // Given
        Map<String, String> attributes = new HashMap<>();
        attributes.put("VisibilityTimeout", "60");
        
        GetQueueAttributesResult result = new GetQueueAttributesResult();
        result.setAttributes(attributes);
        
        when(amazonSQS.getQueueAttributes(any(GetQueueAttributesRequest.class))).thenReturn(result);

        // When
        sqsClient.getVisibilityTimeout(QUEUE_URL);

        // Then
        verify(amazonSQS, times(1)).getQueueAttributes(any(GetQueueAttributesRequest.class));
    }

    @Test
    void shouldHandleMultipleSendMessageCalls() {
        // Given
        SendMessageResult result = new SendMessageResult().withMessageId("msg-multi");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(result);

        // When
        sqsClient.sendMessage(QUEUE_URL, "Message 1");
        sqsClient.sendMessage(QUEUE_URL, "Message 2");
        sqsClient.sendMessage(QUEUE_URL, "Message 3");

        // Then
        verify(amazonSQS, times(3)).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void shouldHandleDifferentQueueUrls() {
        // Given
        String queue1 = "https://sqs.us-east-1.amazonaws.com/111/queue1";
        String queue2 = "https://sqs.us-west-2.amazonaws.com/222/queue2";
        
        SendMessageResult result = new SendMessageResult().withMessageId("msg");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenReturn(result);

        // When
        sqsClient.sendMessage(queue1, "Message for queue 1");
        sqsClient.sendMessage(queue2, "Message for queue 2");

        // Then
        ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
        verify(amazonSQS, times(2)).sendMessage(requestCaptor.capture());

        assertEquals(queue1, requestCaptor.getAllValues().get(0).getQueueUrl());
        assertEquals(queue2, requestCaptor.getAllValues().get(1).getQueueUrl());
    }

    @Test
    void shouldThrowRecoverableExceptionOnSdkError() {
        // Given
        SdkClientException networkError = new SdkClientException("Network error occurred");
        when(amazonSQS.sendMessage(any(SendMessageRequest.class))).thenThrow(networkError);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> sqsClient.sendMessage(QUEUE_URL, MESSAGE_BODY));
        
        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof SdkClientException);
        assertEquals("Network error occurred", exception.getCause().getMessage());
    }

    @Test
    void shouldGetVisibilityTimeoutRequestAttributes() {
        // Given
        Map<String, String> attributes = new HashMap<>();
        attributes.put("VisibilityTimeout", "120");
        
        GetQueueAttributesResult result = new GetQueueAttributesResult();
        result.setAttributes(attributes);
        
        ArgumentCaptor<GetQueueAttributesRequest> requestCaptor = ArgumentCaptor.forClass(GetQueueAttributesRequest.class);
        when(amazonSQS.getQueueAttributes(requestCaptor.capture())).thenReturn(result);

        // When
        sqsClient.getVisibilityTimeout(QUEUE_URL);

        // Then
        GetQueueAttributesRequest capturedRequest = requestCaptor.getValue();
        assertNotNull(capturedRequest.getAttributeNames());
        assertEquals(1, capturedRequest.getAttributeNames().size());
        assertEquals("VisibilityTimeout", capturedRequest.getAttributeNames().get(0));
    }
}
