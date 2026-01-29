package com.inttra.mercury.common.task;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.common.messaging.SQSClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AbstractTaskTest {

    @Mock
    private SQSClient mockSqsClient;

    @Mock
    private Message mockMessage;

    private TestableTask testableTask;
    private boolean processWasCalled;
    private Message processedMessage;
    private String processedQueueUrl;

    @BeforeEach
    void setUp() {
        processWasCalled = false;
        processedMessage = null;
        processedQueueUrl = null;
        testableTask = new TestableTask(mockSqsClient);
    }

    @Test
    void constructor_ShouldSetSQSClient() {
        // Arrange & Act
        TestableTask task = new TestableTask(mockSqsClient);

        // Assert
        assertNotNull(task);
    }

    @Test
    void execute_ShouldCallProcessMethod_WhenMessageIsValid() {
        // Arrange
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
        String messageId = "test-message-id-12345";
        String receiptHandle = "test-receipt-handle";

        when(mockMessage.getMessageId()).thenReturn(messageId);
        when(mockMessage.getReceiptHandle()).thenReturn(receiptHandle);

        // Act
        testableTask.execute(mockMessage, queueUrl);

        // Assert
        assertTrue(processWasCalled, "process() method should have been called");
        assertEquals(mockMessage, processedMessage);
        assertEquals(queueUrl, processedQueueUrl);
    }

    @Test
    void execute_ShouldDeleteMessage_AfterSuccessfulProcessing() {
        // Arrange
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
        String messageId = "test-message-id-12345";
        String receiptHandle = "test-receipt-handle";

        when(mockMessage.getMessageId()).thenReturn(messageId);
        when(mockMessage.getReceiptHandle()).thenReturn(receiptHandle);

        // Act
        testableTask.execute(mockMessage, queueUrl);

        // Assert
        verify(mockSqsClient).deleteMessage(eq(queueUrl), eq(receiptHandle));
    }

    @Test
    void execute_ShouldLogMessageId_WhenProcessingStarts() {
        // Arrange
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
        String messageId = "test-message-id-12345";
        String receiptHandle = "test-receipt-handle";

        when(mockMessage.getMessageId()).thenReturn(messageId);
        when(mockMessage.getReceiptHandle()).thenReturn(receiptHandle);

        // Act
        testableTask.execute(mockMessage, queueUrl);

        // Assert
        verify(mockMessage, atLeast(2)).getMessageId(); // Called for logging at start and end
    }

    @Test
    void execute_ShouldHandleException_WhenProcessThrowsException() {
        // Arrange
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
        String messageId = "test-message-id-12345";

        when(mockMessage.getMessageId()).thenReturn(messageId);

        testableTask = new TestableTask(mockSqsClient) {
            @Override
            public void process(Message message, String queueUrl) {
                super.process(message, queueUrl);
                throw new RuntimeException("Test exception during processing");
            }
        };

        // Act - should not throw exception
        assertDoesNotThrow(() -> testableTask.execute(mockMessage, queueUrl));

        // Assert
        verify(mockSqsClient, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    void execute_ShouldNotDeleteMessage_WhenExceptionOccurs() {
        // Arrange
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
        String messageId = "test-message-id-12345";

        when(mockMessage.getMessageId()).thenReturn(messageId);

        testableTask = new TestableTask(mockSqsClient) {
            @Override
            public void process(Message message, String queueUrl) {
                throw new IllegalArgumentException("Invalid message format");
            }
        };

        // Act
        testableTask.execute(mockMessage, queueUrl);

        // Assert
        verify(mockSqsClient, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    void execute_ShouldCalculateProcessingTime() {
        // Arrange
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
        String messageId = "test-message-id-12345";
        String receiptHandle = "test-receipt-handle";

        when(mockMessage.getMessageId()).thenReturn(messageId);
        when(mockMessage.getReceiptHandle()).thenReturn(receiptHandle);

        testableTask = new TestableTask(mockSqsClient) {
            @Override
            public void process(Message message, String queueUrl) {
                super.process(message, queueUrl);
                try {
                    Thread.sleep(10); // Simulate some processing time
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        };

        // Act
        long startTime = System.currentTimeMillis();
        testableTask.execute(mockMessage, queueUrl);
        long endTime = System.currentTimeMillis();

        // Assert
        assertTrue(endTime - startTime >= 10, "Processing should take at least 10ms");
        verify(mockMessage, atLeast(2)).getMessageId(); // Logged at start and end with timing
    }

    @Test
    void execute_ShouldHandleNullPointerException_WhenMessageIsNull() {
        // Arrange
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";

        // Act & Assert - should not throw exception, caught internally
        assertDoesNotThrow(() -> testableTask.execute(null, queueUrl));
        verify(mockSqsClient, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    void execute_ShouldDeleteMessage_WithCorrectReceiptHandle() {
        // Arrange
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
        String messageId = "test-message-id-12345";
        String receiptHandle = "AQEBwJnKyrHigUMZj6rYigCgxlaS3SLy0a...";

        when(mockMessage.getMessageId()).thenReturn(messageId);
        when(mockMessage.getReceiptHandle()).thenReturn(receiptHandle);

        // Act
        testableTask.execute(mockMessage, queueUrl);

        // Assert
        ArgumentCaptor<String> queueUrlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> receiptHandleCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(mockSqsClient).deleteMessage(queueUrlCaptor.capture(), receiptHandleCaptor.capture());
        
        assertEquals(queueUrl, queueUrlCaptor.getValue());
        assertEquals(receiptHandle, receiptHandleCaptor.getValue());
    }

    @Test
    void execute_ShouldProcessMultipleMessages_Sequentially() {
        // Arrange
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
        
        Message message1 = mock(Message.class);
        when(message1.getMessageId()).thenReturn("msg-1");
        when(message1.getReceiptHandle()).thenReturn("receipt-1");
        
        Message message2 = mock(Message.class);
        when(message2.getMessageId()).thenReturn("msg-2");
        when(message2.getReceiptHandle()).thenReturn("receipt-2");

        // Act
        testableTask.execute(message1, queueUrl);
        testableTask.execute(message2, queueUrl);

        // Assert
        verify(mockSqsClient).deleteMessage(eq(queueUrl), eq("receipt-1"));
        verify(mockSqsClient).deleteMessage(eq(queueUrl), eq("receipt-2"));
        verify(mockSqsClient, times(2)).deleteMessage(anyString(), anyString());
    }

    @Test
    void execute_ShouldHandleExceptionInDeleteMessage() {
        // Arrange
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/test-queue";
        String messageId = "test-message-id-12345";
        String receiptHandle = "test-receipt-handle";

        when(mockMessage.getMessageId()).thenReturn(messageId);
        when(mockMessage.getReceiptHandle()).thenReturn(receiptHandle);
        doThrow(new RuntimeException("SQS delete failed")).when(mockSqsClient)
                .deleteMessage(anyString(), anyString());

        // Act - should not throw exception
        assertDoesNotThrow(() -> testableTask.execute(mockMessage, queueUrl));

        // Assert
        assertTrue(processWasCalled, "process() should have been called before delete failed");
    }

    /**
     * Concrete implementation of AbstractTask for testing purposes
     */
    private class TestableTask extends AbstractTask {

        public TestableTask(SQSClient sqsClient) {
            super(sqsClient);
        }

        @Override
        public void process(Message message, String queueUrl) {
            processWasCalled = true;
            processedMessage = message;
            processedQueueUrl = queueUrl;
        }
    }
}
