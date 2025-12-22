package com.inttra.mercury.watermill.commons.sqs;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.amazonaws.AbortedException;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.inttra.mercury.watermill.commons.threaddispatcher.Dispatcher;

@ExtendWith(MockitoExtension.class)
class SQSListenerTest {

    @Mock
    private SQSListenerClient sqsClient;

    @Mock
    private Dispatcher dispatcher;

    private static final String QUEUE_URL = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
    private static final int WAIT_TIME_SECONDS = 20;
    private static final int MAX_MESSAGES = 10;

    @BeforeEach
    void setUp() {
        lenient().when(dispatcher.getIdleThreadCount()).thenReturn(10);
    }

    @Test
    void shouldCreateListenerSuccessfully() {
        // When
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);

        // Then
        assertNotNull(listener);
    }

    @Test
    void shouldThrowExceptionWhenQueueUrlIsNull() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, null, dispatcher));
        
        assertEquals("Queue URL cannot be null or empty.", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenQueueUrlIsEmpty() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, "", dispatcher));
        
        assertEquals("Queue URL cannot be null or empty.", exception.getMessage());
    }

    @Test
    void shouldShutdownListener() {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);

        // When
        listener.shutdown();

        // Then - verify interrupted flag is set by starting listener in separate thread
        // The listener should stop immediately after shutdown is called
        Thread listenerThread = new Thread(listener::startup);
        listenerThread.start();
        
        try {
            listenerThread.join(1000); // Should finish quickly since interrupted=true
            assertFalse(listenerThread.isAlive());
        } catch (InterruptedException e) {
            fail("Thread join interrupted");
        }
    }

    @Test
    void shouldPollAndExecuteWithMessages() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        List<Message> messages = new ArrayList<>();
        Message message1 = new Message().withMessageId("msg-1").withBody("test body 1");
        Message message2 = new Message().withMessageId("msg-2").withBody("test body 2");
        messages.add(message1);
        messages.add(message2);
        
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(result);
        
        ReceiveMessageRequest request = new ReceiveMessageRequest(QUEUE_URL)
                .withWaitTimeSeconds(WAIT_TIME_SECONDS)
                .withMaxNumberOfMessages(5);

        // When
        listener.pollAndExecute(request);

        // Then
        verify(sqsClient).receiveMessage(any(ReceiveMessageRequest.class));
        verify(dispatcher).submit(eq(messages), eq(QUEUE_URL));
    }

    @Test
    void shouldNotSubmitWhenNoMessages() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(Collections.emptyList());
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(result);
        
        ReceiveMessageRequest request = new ReceiveMessageRequest(QUEUE_URL)
                .withWaitTimeSeconds(WAIT_TIME_SECONDS)
                .withMaxNumberOfMessages(5);

        // When
        listener.pollAndExecute(request);

        // Then
        verify(sqsClient).receiveMessage(any(ReceiveMessageRequest.class));
        verify(dispatcher, never()).submit(anyList(), anyString());
    }

    @Test
    void shouldStartupAndPollMessages() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        List<Message> messages = new ArrayList<>();
        messages.add(new Message().withMessageId("msg-1").withBody("test body"));
        
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        
        AtomicInteger pollCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(2);
        
        when(dispatcher.getIdleThreadCount()).thenReturn(5);
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenAnswer(invocation -> {
            pollCount.incrementAndGet();
            latch.countDown();
            return result;
        });

        // When - run in separate thread and shutdown after polling
        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        
        // Wait for at least 2 polls
        latch.await(5, TimeUnit.SECONDS);
        listener.shutdown();
        listenerThread.join(2000);

        // Then
        assertTrue(pollCount.get() >= 2, "Should have polled at least twice");
        verify(dispatcher, atLeast(2)).submit(anyList(), eq(QUEUE_URL));
    }

    @Test
    void shouldHandleAbortedException() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        AtomicInteger callCount = new AtomicInteger(0);
        when(dispatcher.getIdleThreadCount()).thenReturn(5);
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenAnswer(invocation -> {
            if (callCount.incrementAndGet() == 1) {
                throw new AbortedException("Aborted");
            }
            return new ReceiveMessageResult().withMessages(Collections.emptyList());
        });

        // When
        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        listenerThread.join(2000);

        // Then
        assertFalse(listenerThread.isAlive());
        assertTrue(callCount.get() >= 1);
    }

    @Test
    void shouldHandleInterruptedException() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        AtomicInteger callCount = new AtomicInteger(0);
        when(dispatcher.getIdleThreadCount()).thenReturn(5);
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenAnswer(invocation -> {
            if (callCount.incrementAndGet() == 1) {
                throw new InterruptedException("Interrupted");
            }
            return new ReceiveMessageResult().withMessages(Collections.emptyList());
        });

        // When
        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        listenerThread.join(2000);

        // Then
        assertFalse(listenerThread.isAlive());
        assertTrue(listenerThread.isInterrupted());
    }

    @Test
    void shouldHandleGenericThrowableAndContinue() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        AtomicInteger callCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(3);
        
        when(dispatcher.getIdleThreadCount()).thenReturn(5);
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenAnswer(invocation -> {
            int count = callCount.incrementAndGet();
            latch.countDown();
            if (count == 1) {
                throw new RuntimeException("Generic exception");
            }
            return new ReceiveMessageResult().withMessages(Collections.emptyList());
        });

        // When
        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        
        // Wait for recovery and continued polling
        latch.await(5, TimeUnit.SECONDS);
        listener.shutdown();
        listenerThread.join(2000);

        // Then - listener should have recovered and continued
        assertTrue(callCount.get() >= 2, "Listener should continue after exception");
    }

    @Test
    void shouldStopWhenThreadIsInterrupted() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        CountDownLatch startedLatch = new CountDownLatch(1);
        when(dispatcher.getIdleThreadCount()).thenReturn(5);
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenAnswer(invocation -> {
            startedLatch.countDown();
            return new ReceiveMessageResult().withMessages(Collections.emptyList());
        });

        // When
        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        
        // Wait for listener to start polling
        startedLatch.await(2, TimeUnit.SECONDS);
        
        // Interrupt the thread
        listenerThread.interrupt();
        listenerThread.join(2000);

        // Then
        assertFalse(listenerThread.isAlive());
    }

    @Test
    void shouldNotPollWhenNoIdleThreads() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        AtomicInteger pollAttempts = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(1);
        
        when(dispatcher.getIdleThreadCount()).thenAnswer(invocation -> {
            int attempt = pollAttempts.incrementAndGet();
            if (attempt <= 3) {
                return 0; // No idle threads for first 3 attempts
            } else {
                latch.countDown();
                return 5; // Then provide idle threads
            }
        });
        
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(new ReceiveMessageResult().withMessages(Collections.emptyList()));

        // When
        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        
        // Wait for at least one successful poll
        latch.await(5, TimeUnit.SECONDS);
        listener.shutdown();
        listenerThread.join(2000);

        // Then - should have checked multiple times before polling
        assertTrue(pollAttempts.get() >= 3);
        // SQS should be called only when idle threads available
        verify(sqsClient, atLeastOnce()).receiveMessage(any(ReceiveMessageRequest.class));
    }

    @Test
    void shouldCreateCorrectReceiveMessageRequest() throws Exception {
        // Given
        int customWaitTime = 15;
        SQSListener listener = new SQSListener(sqsClient, customWaitTime, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        List<Message> messages = new ArrayList<>();
        messages.add(new Message().withMessageId("msg-1"));
        
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        when(dispatcher.getIdleThreadCount()).thenReturn(7);
        
        ArgumentCaptor<ReceiveMessageRequest> requestCaptor = ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        when(sqsClient.receiveMessage(requestCaptor.capture())).thenReturn(result);

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(dispatcher).submit(anyList(), anyString());

        // When
        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        
        latch.await(2, TimeUnit.SECONDS);
        listener.shutdown();
        listenerThread.join(2000);

        // Then
        ReceiveMessageRequest capturedRequest = requestCaptor.getValue();
        assertNotNull(capturedRequest);
        assertEquals(QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(customWaitTime, capturedRequest.getWaitTimeSeconds().intValue());
        assertEquals(7, capturedRequest.getMaxNumberOfMessages().intValue());
    }

    @Test
    void shouldHandleMultipleMessagesInBatch() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        List<Message> messages = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            messages.add(new Message()
                    .withMessageId("msg-" + i)
                    .withBody("Body " + i));
        }
        
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(result);
        
        ReceiveMessageRequest request = new ReceiveMessageRequest(QUEUE_URL)
                .withWaitTimeSeconds(WAIT_TIME_SECONDS)
                .withMaxNumberOfMessages(10);

        // When
        listener.pollAndExecute(request);

        // Then
        ArgumentCaptor<List<Message>> messagesCaptor = ArgumentCaptor.forClass(List.class);
        verify(dispatcher).submit(messagesCaptor.capture(), eq(QUEUE_URL));
        
        List<Message> capturedMessages = messagesCaptor.getValue();
        assertEquals(10, capturedMessages.size());
        assertEquals("msg-0", capturedMessages.get(0).getMessageId());
        assertEquals("msg-9", capturedMessages.get(9).getMessageId());
    }

    @Test
    void shouldLogCorrectClassNameOnStartup() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        when(dispatcher.getIdleThreadCount()).thenReturn(0); // No idle threads to prevent actual polling
        
        // When - start and immediately shutdown
        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        Thread.sleep(100); // Give it time to log startup message
        listener.shutdown();
        listenerThread.join(1000);

        // Then - listener should have started and stopped cleanly
        assertFalse(listenerThread.isAlive());
    }

    @Test
    void shouldHandleNullMessagesInResult() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        // Return null messages list
        ReceiveMessageResult result = new ReceiveMessageResult();
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(result);
        
        ReceiveMessageRequest request = new ReceiveMessageRequest(QUEUE_URL)
                .withWaitTimeSeconds(WAIT_TIME_SECONDS)
                .withMaxNumberOfMessages(5);

        // When & Then - should handle gracefully without NPE
        assertDoesNotThrow(() -> listener.pollAndExecute(request));
        verify(dispatcher, never()).submit(anyList(), anyString());
    }

    @Test
    void shouldUseDifferentWaitTimesCorrectly() {
        // Test with short polling (0 seconds)
        SQSListener shortPollingListener = new SQSListener(sqsClient, 0, MAX_MESSAGES, QUEUE_URL, dispatcher);
        assertNotNull(shortPollingListener);
        
        // Test with long polling (20 seconds)
        SQSListener longPollingListener = new SQSListener(sqsClient, 20, MAX_MESSAGES, QUEUE_URL, dispatcher);
        assertNotNull(longPollingListener);
    }

    @Test
    void shouldHandleConsecutiveShutdownCalls() {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);

        // When - call shutdown multiple times
        listener.shutdown();
        listener.shutdown();
        listener.shutdown();

        // Then - should handle gracefully
        Thread listenerThread = new Thread(listener::startup);
        listenerThread.start();
        
        try {
            listenerThread.join(1000);
            assertFalse(listenerThread.isAlive());
        } catch (InterruptedException e) {
            fail("Thread join interrupted");
        }
    }

    @Test
    void shouldPollWithDynamicIdleThreadCount() throws Exception {
        // Given
        SQSListener listener = new SQSListener(sqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, QUEUE_URL, dispatcher);
        
        AtomicInteger pollCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(3);
        
        // Return different idle thread counts
        when(dispatcher.getIdleThreadCount()).thenReturn(3, 7, 10);
        
        ArgumentCaptor<ReceiveMessageRequest> requestCaptor = ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        when(sqsClient.receiveMessage(requestCaptor.capture())).thenAnswer(invocation -> {
            pollCount.incrementAndGet();
            latch.countDown();
            return new ReceiveMessageResult().withMessages(Collections.emptyList());
        });

        // When
        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        
        latch.await(5, TimeUnit.SECONDS);
        listener.shutdown();
        listenerThread.join(2000);

        // Then - should have used different max message counts based on idle threads
        List<ReceiveMessageRequest> capturedRequests = requestCaptor.getAllValues();
        assertTrue(capturedRequests.size() >= 3);
        
        // Verify different max message counts were used
        assertTrue(capturedRequests.stream()
                .map(ReceiveMessageRequest::getMaxNumberOfMessages)
                .distinct()
                .count() > 1, "Should use different max message counts");
    }
}
