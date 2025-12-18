package com.inttra.mercury.common.listener.sqs;

import com.amazonaws.AbortedException;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.inttra.mercury.common.messaging.SQSListenerClient;
import com.inttra.mercury.common.threaddispatcher.Dispatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SQSListenerTest {

    @Mock
    private SQSListenerClient sqs;

    @Mock
    private Dispatcher dispatcher;

    private static final String QUEUE_URL = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
    private static final int WAIT_TIME_SECONDS = 10;
    private static final int MAX_NUMBER_OF_MESSAGES = 5;

    private SQSListener listener;

    @BeforeEach
    void setUp() {
        listener = new SQSListener(sqs, WAIT_TIME_SECONDS, MAX_NUMBER_OF_MESSAGES, QUEUE_URL, dispatcher);
    }


    @Test
    void testConstructor_NullQueueUrl_ThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            new SQSListener(sqs, WAIT_TIME_SECONDS, MAX_NUMBER_OF_MESSAGES, null, dispatcher)
        );
        assertEquals("Queue URL cannot be null or empty.", exception.getMessage());
    }

    @Test
    void testConstructor_EmptyQueueUrl_ThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            new SQSListener(sqs, WAIT_TIME_SECONDS, MAX_NUMBER_OF_MESSAGES, "", dispatcher)
        );
        assertEquals("Queue URL cannot be null or empty.", exception.getMessage());
    }


    @Test
    void testShutdown() {
        listener.shutdown();
        // Verify that shutdown sets the interrupted flag
        // This will be tested through startup behavior
    }

    @Test
    void testPollAndExecute_WithMessages() throws Exception {
        Message message1 = new Message().withMessageId("msg1").withBody("test message 1");
        Message message2 = new Message().withMessageId("msg2").withBody("test message 2");
        List<Message> messages = Arrays.asList(message1, message2);

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageRequest request = new ReceiveMessageRequest(QUEUE_URL);
        request.setWaitTimeSeconds(WAIT_TIME_SECONDS);
        request.setMaxNumberOfMessages(MAX_NUMBER_OF_MESSAGES);

        when(sqs.receiveMessage(request)).thenReturn(result);

        listener.pollAndExecute(request);

        verify(sqs).receiveMessage(request);
        verify(dispatcher).submit(messages, QUEUE_URL);
    }

    @Test
    void testPollAndExecute_NoMessages() throws Exception {
        List<Message> messages = Collections.emptyList();
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageRequest request = new ReceiveMessageRequest(QUEUE_URL);

        when(sqs.receiveMessage(request)).thenReturn(result);

        listener.pollAndExecute(request);

        verify(sqs).receiveMessage(request);
        verify(dispatcher, never()).submit(anyList(), anyString());
    }

    @Test
    void testPollAndExecute_SingleMessage() throws Exception {
        Message message = new Message().withMessageId("msg1").withBody("single message");
        List<Message> messages = Collections.singletonList(message);

        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(messages);
        ReceiveMessageRequest request = new ReceiveMessageRequest(QUEUE_URL);

        when(sqs.receiveMessage(request)).thenReturn(result);

        listener.pollAndExecute(request);

        verify(dispatcher).submit(messages, QUEUE_URL);
    }

    @Test
    void testStartup_ProcessesMessages() throws Exception {
        CountDownLatch latch = new CountDownLatch(2);
        AtomicInteger callCount = new AtomicInteger(0);

        Message message = new Message().withMessageId("msg1");
        ReceiveMessageResult result = new ReceiveMessageResult()
                .withMessages(Collections.singletonList(message));

        when(dispatcher.getIdleThreadCount()).thenAnswer(invocation -> {
            int count = callCount.incrementAndGet();
            if (count <= 2) {
                return 5; // Has idle threads
            } else {
                return 0; // No idle threads to trigger shutdown
            }
        });

        when(sqs.receiveMessage(any(ReceiveMessageRequest.class))).thenAnswer(invocation -> {
            latch.countDown();
            if (latch.getCount() == 0) {
                listener.shutdown();
            }
            return result;
        });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS), "Listener should process messages");
        listenerThread.join(2000);
        assertFalse(listenerThread.isAlive(), "Listener thread should terminate");

        verify(dispatcher, atLeastOnce()).submit(anyList(), eq(QUEUE_URL));
    }

    @Test
    void testStartup_HandlesAbortedException() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        when(dispatcher.getIdleThreadCount()).thenReturn(5);
        when(sqs.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenAnswer(invocation -> {
                    latch.countDown();
                    throw new AbortedException("Aborted");
                });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS), "Should trigger abort exception");
        listenerThread.join(2000);
        assertFalse(listenerThread.isAlive(), "Listener thread should terminate after abort");
    }

    @Test
    void testStartup_HandlesInterruptedException() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        when(dispatcher.getIdleThreadCount()).thenReturn(5);
        when(sqs.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenAnswer(invocation -> {
                    latch.countDown();
                    throw new InterruptedException("Interrupted");
                });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS), "Should trigger interrupt exception");
        listenerThread.join(2000);
        assertFalse(listenerThread.isAlive(), "Listener thread should terminate after interrupt");
    }

    @Test
    void testStartup_HandlesGenericException() throws Exception {
        CountDownLatch latch = new CountDownLatch(2);
        AtomicInteger exceptionCount = new AtomicInteger(0);

        when(dispatcher.getIdleThreadCount()).thenReturn(5);
        when(sqs.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenAnswer(invocation -> {
                    int count = exceptionCount.incrementAndGet();
                    latch.countDown();
                    if (count == 1) {
                        throw new RuntimeException("Generic error");
                    } else {
                        listener.shutdown();
                        return new ReceiveMessageResult().withMessages(Collections.emptyList());
                    }
                });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS), "Should handle generic exception and continue");
        listenerThread.join(2000);
        assertFalse(listenerThread.isAlive(), "Listener thread should terminate");
    }

    @Test
    void testStartup_NoIdleThreads() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger callCount = new AtomicInteger(0);

        when(dispatcher.getIdleThreadCount()).thenAnswer(invocation -> {
            int count = callCount.incrementAndGet();
            latch.countDown();
            if (count > 3) {
                listener.shutdown();
            }
            return 0; // No idle threads
        });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS), "Should check for idle threads");
        listenerThread.join(2000);
        assertFalse(listenerThread.isAlive(), "Listener thread should terminate");

        verify(sqs, never()).receiveMessage(any(ReceiveMessageRequest.class));
    }

    @Test
    void testStartup_ShutdownDuringOperation() throws Exception {
        CountDownLatch startLatch = new CountDownLatch(1);

        when(dispatcher.getIdleThreadCount()).thenReturn(5);
        when(sqs.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenAnswer(invocation -> {
                    startLatch.countDown();
                    Thread.sleep(100); // Simulate processing
                    return new ReceiveMessageResult().withMessages(Collections.emptyList());
                });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        assertTrue(startLatch.await(2, TimeUnit.SECONDS), "Listener should start");
        listener.shutdown();
        listenerThread.join(3000);
        assertFalse(listenerThread.isAlive(), "Listener thread should stop after shutdown");
    }

    @Test
    void testCreateRequestParams_CorrectParameters() throws Exception {
        when(dispatcher.getIdleThreadCount()).thenReturn(7);

        Message message = new Message();
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(Collections.singletonList(message));

        ArgumentCaptor<ReceiveMessageRequest> requestCaptor = ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        when(sqs.receiveMessage(requestCaptor.capture())).thenAnswer(invocation -> {
            listener.shutdown();
            return result;
        });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        listenerThread.join(3000);

        ReceiveMessageRequest capturedRequest = requestCaptor.getValue();
        assertEquals(QUEUE_URL, capturedRequest.getQueueUrl());
        assertEquals(Integer.valueOf(WAIT_TIME_SECONDS), capturedRequest.getWaitTimeSeconds());
        assertEquals(Integer.valueOf(7), capturedRequest.getMaxNumberOfMessages());
    }

    @Test
    void testStartup_ThreadInterruption() throws Exception {
        when(dispatcher.getIdleThreadCount()).thenReturn(5);
        when(sqs.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(new ReceiveMessageResult().withMessages(Collections.emptyList()));

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        Thread.sleep(100); // Let it start
        listenerThread.interrupt(); // Interrupt the thread
        listenerThread.join(3000);
        assertFalse(listenerThread.isAlive(), "Listener thread should stop when interrupted");
    }

    @Test
    void testStartup_DynamicIdleThreadCount() throws Exception {
        CountDownLatch latch = new CountDownLatch(3);
        AtomicInteger callCount = new AtomicInteger(0);

        when(dispatcher.getIdleThreadCount()).thenAnswer(invocation -> {
            int count = callCount.incrementAndGet();
            if (count == 1) return 3;
            if (count == 2) return 7;
            if (count == 3) return 1;
            return 0;
        });

        ArgumentCaptor<ReceiveMessageRequest> requestCaptor = ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        when(sqs.receiveMessage(requestCaptor.capture())).thenAnswer(invocation -> {
            latch.countDown();
            if (latch.getCount() == 0) {
                listener.shutdown();
            }
            return new ReceiveMessageResult().withMessages(Collections.emptyList());
        });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS), "Should process with varying idle thread counts");
        listenerThread.join(2000);

        List<ReceiveMessageRequest> capturedRequests = requestCaptor.getAllValues();
        assertEquals(Integer.valueOf(3), capturedRequests.get(0).getMaxNumberOfMessages());
        assertEquals(Integer.valueOf(7), capturedRequests.get(1).getMaxNumberOfMessages());
        assertEquals(Integer.valueOf(1), capturedRequests.get(2).getMaxNumberOfMessages());
    }
}

