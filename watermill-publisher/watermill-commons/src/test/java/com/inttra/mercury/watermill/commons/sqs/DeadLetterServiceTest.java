package com.inttra.mercury.watermill.commons.sqs;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;

@ExtendWith(MockitoExtension.class)
class DeadLetterServiceTest {

    @Mock
    private SQSListenerClient sqsListener;

    @Mock
    private SQSClient sqsSender;

    private static final String SOURCE_QUEUE = "https://sqs.us-east-1.amazonaws.com/123456789/source-queue";
    private static final String TARGET_QUEUE = "https://sqs.us-east-1.amazonaws.com/123456789/target-dlq";

    private DeadLetterService deadLetterService;

    @BeforeEach
    void setUp() {
        deadLetterService = new DeadLetterService(sqsListener, sqsSender, SOURCE_QUEUE, TARGET_QUEUE);
    }

    @Test
    void shouldCreateDeadLetterServiceSuccessfully() {
        // When
        DeadLetterService service = new DeadLetterService(sqsListener, sqsSender, SOURCE_QUEUE, TARGET_QUEUE);

        // Then
        assertNotNull(service);
    }

    @Test
    void shouldProcessMessagesSuccessfully() {
        // Given
        List<Message> messages = new ArrayList<>();
        Message message1 = new Message()
                .withMessageId("msg-1")
                .withBody("Message body 1")
                .withReceiptHandle("receipt-1");
        Message message2 = new Message()
                .withMessageId("msg-2")
                .withBody("Message body 2")
                .withReceiptHandle("receipt-2");
        messages.add(message1);
        messages.add(message2);

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result)
                .thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then
        verify(sqsListener, atLeastOnce()).receiveMessage(any(ReceiveMessageRequest.class));
        verify(sqsSender).sendMessage(TARGET_QUEUE, "Message body 1");
        verify(sqsSender).sendMessage(TARGET_QUEUE, "Message body 2");
        verify(sqsSender).deleteMessage(SOURCE_QUEUE, "receipt-1");
        verify(sqsSender).deleteMessage(SOURCE_QUEUE, "receipt-2");
    }

    @Test
    void shouldRetryThreeTimesWhenNoMessages() {
        // Given - return empty messages
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then - should call receive 3 times (retry 0, 1, 2)
        verify(sqsListener, times(3)).receiveMessage(any(ReceiveMessageRequest.class));
        verify(sqsSender, never()).sendMessage(anyString(), anyString());
        verify(sqsSender, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    void shouldRetryThreeTimesWhenNullMessages() {
        // Given - return null messages
        ReceiveMessageResult nullResult = new ReceiveMessageResult();
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(nullResult);

        // When
        deadLetterService.run();

        // Then - should call receive 3 times
        verify(sqsListener, times(3)).receiveMessage(any(ReceiveMessageRequest.class));
        verify(sqsSender, never()).sendMessage(anyString(), anyString());
        verify(sqsSender, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    void shouldStopRetryingAfterProcessingMessages() {
        // Given - first call returns empty, second call returns messages, then empty again
        List<Message> messages = new ArrayList<>();
        messages.add(new Message()
                .withMessageId("msg-1")
                .withBody("Body 1")
                .withReceiptHandle("receipt-1"));

        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        ReceiveMessageResult messageResult = new ReceiveMessageResult().withMessages(messages);

        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(emptyResult)
                .thenReturn(messageResult)
                .thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then - should call receive at least twice
        verify(sqsListener, atLeast(2)).receiveMessage(any(ReceiveMessageRequest.class));
        verify(sqsSender).sendMessage(TARGET_QUEUE, "Body 1");
        verify(sqsSender).deleteMessage(SOURCE_QUEUE, "receipt-1");
    }

    @Test
    void shouldProcessMultipleMessagesInSingleBatch() {
        // Given - 10 messages in one batch, then empty
        List<Message> messages = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            messages.add(new Message()
                    .withMessageId("msg-" + i)
                    .withBody("Body " + i)
                    .withReceiptHandle("receipt-" + i));
        }

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result)
                .thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then - all messages should be processed
        verify(sqsSender, times(10)).sendMessage(eq(TARGET_QUEUE), anyString());
        verify(sqsSender, times(10)).deleteMessage(eq(SOURCE_QUEUE), anyString());
    }

    @Test
    void shouldHandleExceptionGracefully() {
        // Given - exception thrown during receive
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenThrow(new RuntimeException("SQS connection error"));

        // When & Then - should not throw exception
        assertDoesNotThrow(() -> deadLetterService.run());
        
        verify(sqsListener).receiveMessage(any(ReceiveMessageRequest.class));
    }

    @Test
    void shouldHandleExceptionDuringSendMessage() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message()
                .withMessageId("msg-1")
                .withBody("Body 1")
                .withReceiptHandle("receipt-1"));

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result)
                .thenReturn(emptyResult);
        doThrow(new RuntimeException("Send failed")).when(sqsSender).sendMessage(anyString(), anyString());

        // When & Then - should not throw exception
        assertDoesNotThrow(() -> deadLetterService.run());
    }

    @Test
    void shouldHandleExceptionDuringDeleteMessage() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message()
                .withMessageId("msg-1")
                .withBody("Body 1")
                .withReceiptHandle("receipt-1"));

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result)
                .thenReturn(emptyResult);
        doThrow(new RuntimeException("Delete failed")).when(sqsSender).deleteMessage(anyString(), anyString());

        // When & Then - should not throw exception
        assertDoesNotThrow(() -> deadLetterService.run());
    }

    @Test
    void shouldSetCorrectReceiveMessageRequestParameters() {
        // Given
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        ArgumentCaptor<ReceiveMessageRequest> requestCaptor = ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        when(sqsListener.receiveMessage(requestCaptor.capture())).thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then
        ReceiveMessageRequest capturedRequest = requestCaptor.getValue();
        assertEquals(SOURCE_QUEUE, capturedRequest.getQueueUrl());
        assertEquals(20, capturedRequest.getWaitTimeSeconds().intValue());
        assertEquals(10, capturedRequest.getMaxNumberOfMessages().intValue());
    }

    @Test
    void shouldProcessMessagesInCorrectOrder() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message().withMessageId("msg-1").withBody("First").withReceiptHandle("r-1"));
        messages.add(new Message().withMessageId("msg-2").withBody("Second").withReceiptHandle("r-2"));
        messages.add(new Message().withMessageId("msg-3").withBody("Third").withReceiptHandle("r-3"));

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result)
                .thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then - verify order of operations
        var inOrder = inOrder(sqsSender);
        inOrder.verify(sqsSender).sendMessage(TARGET_QUEUE, "First");
        inOrder.verify(sqsSender).deleteMessage(SOURCE_QUEUE, "r-1");
        inOrder.verify(sqsSender).sendMessage(TARGET_QUEUE, "Second");
        inOrder.verify(sqsSender).deleteMessage(SOURCE_QUEUE, "r-2");
        inOrder.verify(sqsSender).sendMessage(TARGET_QUEUE, "Third");
        inOrder.verify(sqsSender).deleteMessage(SOURCE_QUEUE, "r-3");
    }

    @Test
    void shouldSendMessageBodyToTargetQueue() {
        // Given
        String messageBody = "{\"orderId\":\"12345\",\"status\":\"FAILED\"}";
        List<Message> messages = new ArrayList<>();
        messages.add(new Message()
                .withMessageId("msg-1")
                .withBody(messageBody)
                .withReceiptHandle("receipt-1"));

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result)
                .thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then
        verify(sqsSender).sendMessage(TARGET_QUEUE, messageBody);
    }

    @Test
    void shouldDeleteMessageUsingCorrectReceiptHandle() {
        // Given
        String receiptHandle = "AQEBwJnKyrHigUMZj6rYigCgxlaS3SLy0a...";
        List<Message> messages = new ArrayList<>();
        messages.add(new Message()
                .withMessageId("msg-1")
                .withBody("Body")
                .withReceiptHandle(receiptHandle));

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result)
                .thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then
        verify(sqsSender).deleteMessage(SOURCE_QUEUE, receiptHandle);
    }

    @Test
    void shouldHandleMixedScenario_MessagesAndRetries() {
        // Given - First two calls empty, third has messages, then empty again
        List<Message> messages = new ArrayList<>();
        messages.add(new Message().withMessageId("msg-1").withBody("Body").withReceiptHandle("r-1"));

        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        ReceiveMessageResult messageResult = new ReceiveMessageResult().withMessages(messages);

        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(emptyResult)  // retry = 1
                .thenReturn(emptyResult)  // retry = 2
                .thenReturn(messageResult) // process (retry resets to 0)
                .thenReturn(emptyResult); // retry = 1, then exits at retry = 3

        // When
        deadLetterService.run();

        // Then
        verify(sqsListener, atLeast(3)).receiveMessage(any(ReceiveMessageRequest.class));
        verify(sqsSender).sendMessage(TARGET_QUEUE, "Body");
        verify(sqsSender).deleteMessage(SOURCE_QUEUE, "r-1");
    }

    @Test
    void shouldHandleSingleMessage() {
        // Given - only one message, then empty
        List<Message> messages = new ArrayList<>();
        messages.add(new Message()
                .withMessageId("msg-single")
                .withBody("Single message body")
                .withReceiptHandle("receipt-single"));

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result)
                .thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then
        verify(sqsSender, times(1)).sendMessage(TARGET_QUEUE, "Single message body");
        verify(sqsSender, times(1)).deleteMessage(SOURCE_QUEUE, "receipt-single");
    }

    @Test
    void shouldUseCorrectQueueUrls() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message()
                .withMessageId("msg-1")
                .withBody("Test")
                .withReceiptHandle("receipt-1"));

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result)
                .thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then - verify correct queue URLs are used
        ArgumentCaptor<ReceiveMessageRequest> receiveCaptor = ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        verify(sqsListener, atLeastOnce()).receiveMessage(receiveCaptor.capture());
        assertEquals(SOURCE_QUEUE, receiveCaptor.getValue().getQueueUrl());

        verify(sqsSender).sendMessage(eq(TARGET_QUEUE), anyString());
        verify(sqsSender).deleteMessage(eq(SOURCE_QUEUE), anyString());
    }

    @Test
    void shouldContinueProcessingAfterFirstBatchAndRetry() {
        // Given - messages in first batch, then empty, then messages again, then empty
        List<Message> batch1 = new ArrayList<>();
        batch1.add(new Message().withMessageId("msg-1").withBody("Batch1").withReceiptHandle("r-1"));

        List<Message> batch2 = new ArrayList<>();
        batch2.add(new Message().withMessageId("msg-2").withBody("Batch2").withReceiptHandle("r-2"));

        ReceiveMessageResult result1 = new ReceiveMessageResult().withMessages(batch1);
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        ReceiveMessageResult result2 = new ReceiveMessageResult().withMessages(batch2);

        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result1)
                .thenReturn(emptyResult)
                .thenReturn(result2)
                .thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then
        verify(sqsListener, atLeast(2)).receiveMessage(any(ReceiveMessageRequest.class));
        verify(sqsSender).sendMessage(TARGET_QUEUE, "Batch1");
        verify(sqsSender).sendMessage(TARGET_QUEUE, "Batch2");
    }

    @Test
    void shouldImplementRunnableInterface() {
        // Then
        assertTrue(deadLetterService instanceof Runnable);
    }

    @Test
    void shouldHandleEmptyStringMessageBody() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message()
                .withMessageId("msg-empty")
                .withBody("")
                .withReceiptHandle("receipt-empty"));

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageResult emptyResult = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsListener.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result)
                .thenReturn(emptyResult);

        // When
        deadLetterService.run();

        // Then
        verify(sqsSender).sendMessage(TARGET_QUEUE, "");
        verify(sqsSender).deleteMessage(SOURCE_QUEUE, "receipt-empty");
    }
}
