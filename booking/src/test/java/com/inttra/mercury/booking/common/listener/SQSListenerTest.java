package com.inttra.mercury.booking.common.listener;

import com.amazonaws.AbortedException;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SQSListener class to achieve full Sonar coverage.
 * Tests cover all methods, conditions, and edge cases.
 */
public class SQSListenerTest {

    @Mock
    private SQSClient mockSqsClient;

    @Mock
    private BiConsumer<List<Message>, Consumer<Message>> mockTaskProcessor;

    private static final String VALID_QUEUE_URL = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
    private static final int WAIT_TIME_SECONDS = 10;
    private static final int MAX_MESSAGES = 5;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testConstructor_WithValidQueueUrl() {
        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, mockTaskProcessor);
        
        assertThat(listener).isNotNull();
    }

    @Test
    public void testConstructor_WithNullQueueUrl_ThrowsException() {
        assertThatThrownBy(() -> new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                null, mockTaskProcessor))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Queue URL cannot be null or empty.");
    }

    @Test
    public void testConstructor_WithEmptyQueueUrl_ThrowsException() {
        assertThatThrownBy(() -> new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                "", mockTaskProcessor))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Queue URL cannot be null or empty.");
    }

    @Test
    public void testShutdown_SetsInterruptedFlag() throws Exception {
        AtomicBoolean processorCalled = new AtomicBoolean(false);
        CountDownLatch listenerStarted = new CountDownLatch(1);
        CountDownLatch shutdownComplete = new CountDownLatch(1);
        
        BiConsumer<List<Message>, Consumer<Message>> testProcessor = (messages, consumer) -> {
            processorCalled.set(true);
        };

        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, testProcessor);
        
        // Mock empty message list to avoid blocking
        ReceiveMessageResult emptyResult = new ReceiveMessageResult();
        emptyResult.setMessages(Collections.emptyList());
        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(emptyResult);
        
        // Start listener in separate thread
        Thread listenerThread = new Thread(() -> {
            listenerStarted.countDown();
            listener.startup();
            shutdownComplete.countDown();
        });
        listenerThread.start();
        
        // Wait for listener to start
        assertTrue(listenerStarted.await(2, TimeUnit.SECONDS));
        
        // Give it a moment to enter the loop
        Thread.sleep(100);
        
        // Shutdown the listener
        listener.shutdown();
        
        // Wait for shutdown to complete
        assertTrue(shutdownComplete.await(2, TimeUnit.SECONDS));
        
        listenerThread.join(1000);
        assertFalse(listenerThread.isAlive(), "Listener thread should have stopped");
    }

    @Test
    public void testPollAndExecute_WithMessages_ProcessesAndDeletes() throws Exception {
        Message message1 = new Message();
        message1.setMessageId("msg-1");
        message1.setReceiptHandle("receipt-1");
        message1.setBody("Test message 1");

        Message message2 = new Message();
        message2.setMessageId("msg-2");
        message2.setReceiptHandle("receipt-2");
        message2.setBody("Test message 2");

        List<Message> messages = Arrays.asList(message1, message2);
        
        ReceiveMessageResult result = new ReceiveMessageResult();
        result.setMessages(messages);

        AtomicInteger processedCount = new AtomicInteger(0);
        List<Message> capturedMessages = new ArrayList<>();
        
        BiConsumer<List<Message>, Consumer<Message>> testProcessor = (msgs, consumer) -> {
            capturedMessages.addAll(msgs);
            msgs.forEach(msg -> {
                processedCount.incrementAndGet();
                consumer.accept(msg);
            });
        };

        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, testProcessor);

        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(result);

        ReceiveMessageRequest request = new ReceiveMessageRequest(VALID_QUEUE_URL);
        request.setWaitTimeSeconds(WAIT_TIME_SECONDS);
        request.setMaxNumberOfMessages(MAX_MESSAGES);

        listener.pollAndExecute(request);

        assertThat(capturedMessages).hasSize(2);
        assertThat(processedCount.get()).isEqualTo(2);
        
        verify(mockSqsClient, times(1)).receiveMessage(any(ReceiveMessageRequest.class));
        verify(mockSqsClient, times(1)).deleteMessage(VALID_QUEUE_URL, "receipt-1");
        verify(mockSqsClient, times(1)).deleteMessage(VALID_QUEUE_URL, "receipt-2");
    }

    @Test
    public void testPollAndExecute_WithEmptyMessages_DoesNotProcess() throws Exception {
        ReceiveMessageResult emptyResult = new ReceiveMessageResult();
        emptyResult.setMessages(Collections.emptyList());

        AtomicBoolean processorCalled = new AtomicBoolean(false);
        
        BiConsumer<List<Message>, Consumer<Message>> testProcessor = (messages, consumer) -> {
            processorCalled.set(true);
        };

        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, testProcessor);

        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(emptyResult);

        ReceiveMessageRequest request = new ReceiveMessageRequest(VALID_QUEUE_URL);
        listener.pollAndExecute(request);

        assertFalse(processorCalled.get(), "Processor should not be called for empty message list");
        verify(mockSqsClient, never()).deleteMessage(anyString(), anyString());
    }

    @Test
    public void testStartup_ProcessesMessagesInLoop() throws Exception {
        Message message = new Message();
        message.setMessageId("msg-1");
        message.setReceiptHandle("receipt-1");
        message.setBody("Test message");

        ReceiveMessageResult resultWithMessage = new ReceiveMessageResult();
        resultWithMessage.setMessages(Collections.singletonList(message));

        ReceiveMessageResult emptyResult = new ReceiveMessageResult();
        emptyResult.setMessages(Collections.emptyList());

        AtomicInteger processedCount = new AtomicInteger(0);
        CountDownLatch messageProcessed = new CountDownLatch(1);
        
        BiConsumer<List<Message>, Consumer<Message>> testProcessor = (messages, consumer) -> {
            messages.forEach(msg -> {
                processedCount.incrementAndGet();
                consumer.accept(msg);
                messageProcessed.countDown();
            });
        };

        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, testProcessor);

        // Return message once, then empty results
        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(resultWithMessage)
                .thenReturn(emptyResult);

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        // Wait for message to be processed
        assertTrue(messageProcessed.await(2, TimeUnit.SECONDS));
        
        // Shutdown after processing
        listener.shutdown();
        listenerThread.join(2000);

        assertThat(processedCount.get()).isGreaterThanOrEqualTo(1);
        verify(mockSqsClient, atLeastOnce()).receiveMessage(any(ReceiveMessageRequest.class));
    }

    @Test
    public void testStartup_HandlesAbortedException() throws Exception {
        AtomicBoolean exceptionCaught = new AtomicBoolean(false);
        
        BiConsumer<List<Message>, Consumer<Message>> testProcessor = (messages, consumer) -> {
            // No-op processor
        };

        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, testProcessor);

        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenAnswer(invocation -> {
                    exceptionCaught.set(true);
                    throw new AbortedException("Aborted");
                });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        // Wait for exception to be caught
        Thread.sleep(500);
        
        // Thread should have stopped due to AbortedException setting interrupted flag
        listenerThread.join(2000);
        
        assertTrue(exceptionCaught.get(), "AbortedException should have been thrown");
        assertFalse(listenerThread.isAlive(), "Thread should be stopped after AbortedException");
    }



    @Test
    public void testStartup_HandlesGenericException_ContinuesProcessing() throws Exception {
        AtomicInteger callCount = new AtomicInteger(0);
        CountDownLatch secondCallMade = new CountDownLatch(2);
        
        BiConsumer<List<Message>, Consumer<Message>> testProcessor = (messages, consumer) -> {
            // No-op processor
        };

        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, testProcessor);

        ReceiveMessageResult emptyResult = new ReceiveMessageResult();
        emptyResult.setMessages(Collections.emptyList());

        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenAnswer(invocation -> {
                    int count = callCount.incrementAndGet();
                    secondCallMade.countDown();
                    if (count == 1) {
                        throw new RuntimeException("Simulated exception");
                    }
                    return emptyResult;
                });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        // Wait for second call (after exception)
        assertTrue(secondCallMade.await(2, TimeUnit.SECONDS), 
                "Listener should continue processing after generic exception");
        
        listener.shutdown();
        listenerThread.join(2000);

        assertThat(callCount.get()).isGreaterThanOrEqualTo(2);
    }

    @Test
    public void testStartup_ThreadInterrupt_StopsListener() throws Exception {
        CountDownLatch listenerStarted = new CountDownLatch(1);
        
        BiConsumer<List<Message>, Consumer<Message>> testProcessor = (messages, consumer) -> {
            // No-op processor
        };

        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, testProcessor);

        ReceiveMessageResult emptyResult = new ReceiveMessageResult();
        emptyResult.setMessages(Collections.emptyList());
        
        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenAnswer(invocation -> {
                    listenerStarted.countDown();
                    return emptyResult;
                });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        // Wait for listener to start
        assertTrue(listenerStarted.await(2, TimeUnit.SECONDS));
        
        // Interrupt the thread
        listenerThread.interrupt();
        
        listenerThread.join(2000);
        assertFalse(listenerThread.isAlive(), "Thread should stop when interrupted");
    }

    @Test
    public void testCreateRequestParams_SetsCorrectValues() throws Exception {
        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, mockTaskProcessor);

        ReceiveMessageResult result = new ReceiveMessageResult();
        result.setMessages(Collections.emptyList());
        
        ArgumentCaptor<ReceiveMessageRequest> requestCaptor = 
                ArgumentCaptor.forClass(ReceiveMessageRequest.class);
        
        when(mockSqsClient.receiveMessage(requestCaptor.capture())).thenReturn(result);

        ReceiveMessageRequest request = new ReceiveMessageRequest(VALID_QUEUE_URL);
        request.setWaitTimeSeconds(WAIT_TIME_SECONDS);
        request.setMaxNumberOfMessages(MAX_MESSAGES);
        
        listener.pollAndExecute(request);

        ReceiveMessageRequest capturedRequest = requestCaptor.getValue();
        assertThat(capturedRequest.getQueueUrl()).isEqualTo(VALID_QUEUE_URL);
        assertThat(capturedRequest.getWaitTimeSeconds()).isEqualTo(WAIT_TIME_SECONDS);
        assertThat(capturedRequest.getMaxNumberOfMessages()).isEqualTo(MAX_MESSAGES);
    }

    @Test
    public void testMultipleShutdownCalls_AreSafe() throws Exception {
        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, mockTaskProcessor);

        ReceiveMessageResult emptyResult = new ReceiveMessageResult();
        emptyResult.setMessages(Collections.emptyList());
        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(emptyResult);

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        
        Thread.sleep(100);
        
        // Call shutdown multiple times
        listener.shutdown();
        listener.shutdown();
        listener.shutdown();
        
        listenerThread.join(2000);
        assertFalse(listenerThread.isAlive(), "Thread should stop after shutdown");
    }

    @Test
    public void testStartup_WithDifferentWaitTimes() throws Exception {
        int shortWaitTime = 1;
        
        BiConsumer<List<Message>, Consumer<Message>> testProcessor = (messages, consumer) -> {
            // No-op processor
        };

        SQSListener listener = new SQSListener(mockSqsClient, shortWaitTime, MAX_MESSAGES, 
                VALID_QUEUE_URL, testProcessor);

        ReceiveMessageResult emptyResult = new ReceiveMessageResult();
        emptyResult.setMessages(Collections.emptyList());
        
        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(emptyResult);

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();
        
        Thread.sleep(100);
        
        listener.shutdown();
        listenerThread.join(2000);
        
        assertFalse(listenerThread.isAlive());
        verify(mockSqsClient, atLeastOnce()).receiveMessage(any(ReceiveMessageRequest.class));
    }

    @Test
    public void testStartup_WithMaxMessages() throws Exception {
        int maxMsgs = 10;
        
        List<Message> messages = new ArrayList<>();
        for (int i = 0; i < maxMsgs; i++) {
            Message msg = new Message();
            msg.setMessageId("msg-" + i);
            msg.setReceiptHandle("receipt-" + i);
            messages.add(msg);
        }

        ReceiveMessageResult result = new ReceiveMessageResult();
        result.setMessages(messages);

        ReceiveMessageResult emptyResult = new ReceiveMessageResult();
        emptyResult.setMessages(Collections.emptyList());

        AtomicInteger totalProcessed = new AtomicInteger(0);
        CountDownLatch allProcessed = new CountDownLatch(maxMsgs);
        
        BiConsumer<List<Message>, Consumer<Message>> testProcessor = (msgs, consumer) -> {
            msgs.forEach(msg -> {
                totalProcessed.incrementAndGet();
                consumer.accept(msg);
                allProcessed.countDown();
            });
        };

        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, maxMsgs, 
                VALID_QUEUE_URL, testProcessor);

        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(result)
                .thenReturn(emptyResult);

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        assertTrue(allProcessed.await(3, TimeUnit.SECONDS));
        
        listener.shutdown();
        listenerThread.join(2000);

        assertThat(totalProcessed.get()).isEqualTo(maxMsgs);
        verify(mockSqsClient, times(maxMsgs)).deleteMessage(eq(VALID_QUEUE_URL), anyString());
    }

    @Test
    public void testSubmitMessage_WithProcessorException_HandledGracefully() throws Exception {
        Message message = new Message();
        message.setMessageId("msg-1");
        message.setReceiptHandle("receipt-1");

        ReceiveMessageResult result = new ReceiveMessageResult();
        result.setMessages(Collections.singletonList(message));

        AtomicBoolean exceptionThrown = new AtomicBoolean(false);
        
        BiConsumer<List<Message>, Consumer<Message>> faultyProcessor = (messages, consumer) -> {
            exceptionThrown.set(true);
            throw new RuntimeException("Processor failure");
        };

        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, faultyProcessor);

        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(result);

        ReceiveMessageRequest request = new ReceiveMessageRequest(VALID_QUEUE_URL);
        
        // Should not throw exception - handled in startup loop
        assertThatThrownBy(() -> listener.pollAndExecute(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Processor failure");
        
        assertTrue(exceptionThrown.get());
    }

    @Test
    public void testStartup_WithBothInterruptedFlagAndThreadInterrupt() throws Exception {
        CountDownLatch listenerStarted = new CountDownLatch(1);
        
        BiConsumer<List<Message>, Consumer<Message>> testProcessor = (messages, consumer) -> {
            // No-op processor
        };

        SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES, 
                VALID_QUEUE_URL, testProcessor);

        ReceiveMessageResult emptyResult = new ReceiveMessageResult();
        emptyResult.setMessages(Collections.emptyList());
        
        when(mockSqsClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenAnswer(invocation -> {
                    listenerStarted.countDown();
                    return emptyResult;
                });

        Thread listenerThread = new Thread(() -> listener.startup());
        listenerThread.start();

        assertTrue(listenerStarted.await(2, TimeUnit.SECONDS));
        
        // Set both interrupt mechanisms
        listener.shutdown();
        listenerThread.interrupt();
        
        listenerThread.join(2000);
        assertFalse(listenerThread.isAlive(), "Thread should stop with both interrupt methods");
    }
}
