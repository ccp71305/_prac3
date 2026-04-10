package com.inttra.mercury.booking.common.listener;

import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SQSListener (cloud-sdk migration).
 * Tests cover construction, polling, message processing, shutdown, and error handling.
 */
@ExtendWith(MockitoExtension.class)
public class SQSListenerTest {

    @Mock
    private SQSClient mockSqsClient;

    private static final String VALID_QUEUE_URL = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
    private static final int WAIT_TIME_SECONDS = 10;
    private static final int MAX_MESSAGES = 5;

    // ========================================
    // Construction tests
    // ========================================

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("should create listener with valid queue URL")
        public void constructor_validQueueUrl() {
            @SuppressWarnings("unchecked")
            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> processor = mock(BiConsumer.class);

            SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    VALID_QUEUE_URL, processor);

            assertThat(listener).isNotNull();
        }

        @Test
        @DisplayName("should throw when queue URL is null")
        public void constructor_nullQueueUrl_throws() {
            @SuppressWarnings("unchecked")
            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> processor = mock(BiConsumer.class);

            assertThatThrownBy(() -> new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    null, processor))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Queue URL cannot be null or empty.");
        }

        @Test
        @DisplayName("should throw when queue URL is empty")
        public void constructor_emptyQueueUrl_throws() {
            @SuppressWarnings("unchecked")
            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> processor = mock(BiConsumer.class);

            assertThatThrownBy(() -> new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    "", processor))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Queue URL cannot be null or empty.");
        }
    }

    // ========================================
    // pollAndExecute tests
    // ========================================

    @Nested
    @DisplayName("pollAndExecute")
    class PollAndExecuteTests {

        @Test
        @DisplayName("should process messages and delete them via callback")
        @SuppressWarnings("unchecked")
        public void pollAndExecute_withMessages_processesAndDeletes() throws Exception {
            QueueMessage<String> msg1 = mock(QueueMessage.class);
            when(msg1.getReceiptHandle()).thenReturn("receipt-1");

            QueueMessage<String> msg2 = mock(QueueMessage.class);
            when(msg2.getReceiptHandle()).thenReturn("receipt-2");

            List<QueueMessage<String>> messages = Arrays.asList(msg1, msg2);

            AtomicInteger processedCount = new AtomicInteger(0);
            List<QueueMessage<String>> capturedMessages = new ArrayList<>();

            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> testProcessor = (msgs, consumer) -> {
                capturedMessages.addAll(msgs);
                msgs.forEach(msg -> {
                    processedCount.incrementAndGet();
                    consumer.accept(msg);
                });
            };

            SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    VALID_QUEUE_URL, testProcessor);

            when(mockSqsClient.receiveMessage(VALID_QUEUE_URL, MAX_MESSAGES, WAIT_TIME_SECONDS))
                    .thenReturn(messages);

            listener.pollAndExecute();

            assertThat(capturedMessages).hasSize(2);
            assertThat(processedCount.get()).isEqualTo(2);

            verify(mockSqsClient).receiveMessage(VALID_QUEUE_URL, MAX_MESSAGES, WAIT_TIME_SECONDS);
            verify(mockSqsClient).deleteMessage(VALID_QUEUE_URL, "receipt-1");
            verify(mockSqsClient).deleteMessage(VALID_QUEUE_URL, "receipt-2");
        }

        @Test
        @DisplayName("should not invoke processor when no messages")
        @SuppressWarnings("unchecked")
        public void pollAndExecute_noMessages_doesNotProcess() throws Exception {
            AtomicBoolean processorCalled = new AtomicBoolean(false);

            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> testProcessor = (msgs, consumer) -> {
                processorCalled.set(true);
            };

            SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    VALID_QUEUE_URL, testProcessor);

            when(mockSqsClient.receiveMessage(VALID_QUEUE_URL, MAX_MESSAGES, WAIT_TIME_SECONDS))
                    .thenReturn(Collections.emptyList());

            listener.pollAndExecute();

            assertFalse(processorCalled.get(), "Processor should not be called for empty message list");
            verify(mockSqsClient, never()).deleteMessage(anyString(), anyString());
        }

        @Test
        @DisplayName("should propagate processor exception")
        @SuppressWarnings("unchecked")
        public void pollAndExecute_processorThrows() throws Exception {
            QueueMessage<String> msg = mock(QueueMessage.class);

            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> faultyProcessor = (msgs, consumer) -> {
                throw new RuntimeException("Processor failure");
            };

            SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    VALID_QUEUE_URL, faultyProcessor);

            when(mockSqsClient.receiveMessage(VALID_QUEUE_URL, MAX_MESSAGES, WAIT_TIME_SECONDS))
                    .thenReturn(Collections.singletonList(msg));

            assertThatThrownBy(() -> listener.pollAndExecute())
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Processor failure");
        }
    }

    // ========================================
    // shutdown tests
    // ========================================

    @Nested
    @DisplayName("shutdown")
    class ShutdownTests {

        @Test
        @DisplayName("should stop listener when shutdown is called")
        @SuppressWarnings("unchecked")
        public void shutdown_stopsListener() throws Exception {
            CountDownLatch listenerStarted = new CountDownLatch(1);
            CountDownLatch shutdownComplete = new CountDownLatch(1);

            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> testProcessor = (msgs, consumer) -> {};

            SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    VALID_QUEUE_URL, testProcessor);

            when(mockSqsClient.receiveMessage(VALID_QUEUE_URL, MAX_MESSAGES, WAIT_TIME_SECONDS))
                    .thenAnswer(invocation -> {
                        listenerStarted.countDown();
                        return Collections.emptyList();
                    });

            Thread listenerThread = new Thread(() -> {
                listener.startup();
                shutdownComplete.countDown();
            });
            listenerThread.start();

            assertTrue(listenerStarted.await(2, TimeUnit.SECONDS));
            Thread.sleep(100);

            listener.shutdown();

            assertTrue(shutdownComplete.await(2, TimeUnit.SECONDS));
            listenerThread.join(1000);
            assertFalse(listenerThread.isAlive(), "Listener thread should have stopped");
        }

        @Test
        @DisplayName("multiple shutdown calls are safe")
        @SuppressWarnings("unchecked")
        public void shutdown_multipleCalls_safe() throws Exception {
            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> testProcessor = (msgs, consumer) -> {};

            SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    VALID_QUEUE_URL, testProcessor);

            when(mockSqsClient.receiveMessage(VALID_QUEUE_URL, MAX_MESSAGES, WAIT_TIME_SECONDS))
                    .thenReturn(Collections.emptyList());

            Thread listenerThread = new Thread(() -> listener.startup());
            listenerThread.start();
            Thread.sleep(100);

            listener.shutdown();
            listener.shutdown();
            listener.shutdown();

            listenerThread.join(2000);
            assertFalse(listenerThread.isAlive(), "Thread should stop after shutdown");
        }
    }

    // ========================================
    // startup loop tests
    // ========================================

    @Nested
    @DisplayName("startup")
    class StartupTests {

        @Test
        @DisplayName("should process messages in loop until shutdown")
        @SuppressWarnings("unchecked")
        public void startup_processesInLoop() throws Exception {
            QueueMessage<String> message = mock(QueueMessage.class);
            when(message.getReceiptHandle()).thenReturn("receipt-1");

            AtomicInteger processedCount = new AtomicInteger(0);
            CountDownLatch messageProcessed = new CountDownLatch(1);

            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> testProcessor = (msgs, consumer) -> {
                msgs.forEach(msg -> {
                    processedCount.incrementAndGet();
                    consumer.accept(msg);
                    messageProcessed.countDown();
                });
            };

            SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    VALID_QUEUE_URL, testProcessor);

            when(mockSqsClient.receiveMessage(VALID_QUEUE_URL, MAX_MESSAGES, WAIT_TIME_SECONDS))
                    .thenReturn(Collections.singletonList(message))
                    .thenReturn(Collections.emptyList());

            Thread listenerThread = new Thread(() -> listener.startup());
            listenerThread.start();

            assertTrue(messageProcessed.await(2, TimeUnit.SECONDS));

            listener.shutdown();
            listenerThread.join(2000);

            assertThat(processedCount.get()).isGreaterThanOrEqualTo(1);
            verify(mockSqsClient, atLeastOnce()).receiveMessage(VALID_QUEUE_URL, MAX_MESSAGES, WAIT_TIME_SECONDS);
        }

        @Test
        @DisplayName("should handle generic exceptions and continue processing")
        @SuppressWarnings("unchecked")
        public void startup_handlesGenericException_continues() throws Exception {
            AtomicInteger callCount = new AtomicInteger(0);
            CountDownLatch secondCallMade = new CountDownLatch(2);

            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> testProcessor = (msgs, consumer) -> {};

            SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    VALID_QUEUE_URL, testProcessor);

            when(mockSqsClient.receiveMessage(VALID_QUEUE_URL, MAX_MESSAGES, WAIT_TIME_SECONDS))
                    .thenAnswer(invocation -> {
                        int count = callCount.incrementAndGet();
                        secondCallMade.countDown();
                        if (count == 1) {
                            throw new RuntimeException("Simulated exception");
                        }
                        return Collections.emptyList();
                    });

            Thread listenerThread = new Thread(() -> listener.startup());
            listenerThread.start();

            assertTrue(secondCallMade.await(2, TimeUnit.SECONDS),
                    "Listener should continue processing after generic exception");

            listener.shutdown();
            listenerThread.join(2000);

            assertThat(callCount.get()).isGreaterThanOrEqualTo(2);
        }

        @Test
        @DisplayName("should stop listener when thread is interrupted")
        @SuppressWarnings("unchecked")
        public void startup_threadInterrupt_stopsListener() throws Exception {
            CountDownLatch listenerStarted = new CountDownLatch(1);

            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> testProcessor = (msgs, consumer) -> {};

            SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    VALID_QUEUE_URL, testProcessor);

            when(mockSqsClient.receiveMessage(VALID_QUEUE_URL, MAX_MESSAGES, WAIT_TIME_SECONDS))
                    .thenAnswer(invocation -> {
                        listenerStarted.countDown();
                        return Collections.emptyList();
                    });

            Thread listenerThread = new Thread(() -> listener.startup());
            listenerThread.start();

            assertTrue(listenerStarted.await(2, TimeUnit.SECONDS));

            listenerThread.interrupt();

            listenerThread.join(2000);
            assertFalse(listenerThread.isAlive(), "Thread should stop when interrupted");
        }

        @Test
        @DisplayName("should handle InterruptedException and stop")
        @SuppressWarnings("unchecked")
        public void startup_interruptedException_stops() throws Exception {
            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> testProcessor = (msgs, consumer) -> {};

            SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, MAX_MESSAGES,
                    VALID_QUEUE_URL, testProcessor);

            when(mockSqsClient.receiveMessage(VALID_QUEUE_URL, MAX_MESSAGES, WAIT_TIME_SECONDS))
                    .thenAnswer(invocation -> {
                        throw new InterruptedException("Thread interrupted");
                    });

            Thread listenerThread = new Thread(() -> listener.startup());
            listenerThread.start();

            listenerThread.join(2000);
            assertFalse(listenerThread.isAlive(), "Thread should stop after InterruptedException");
        }

        @Test
        @DisplayName("should process batch of max messages")
        @SuppressWarnings("unchecked")
        public void startup_processesMaxMessages() throws Exception {
            int maxMsgs = 10;

            List<QueueMessage<String>> messages = new ArrayList<>();
            for (int i = 0; i < maxMsgs; i++) {
                QueueMessage<String> msg = mock(QueueMessage.class);
                when(msg.getReceiptHandle()).thenReturn("receipt-" + i);
                messages.add(msg);
            }

            AtomicInteger totalProcessed = new AtomicInteger(0);
            CountDownLatch allProcessed = new CountDownLatch(maxMsgs);

            BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> testProcessor = (msgs, consumer) -> {
                msgs.forEach(msg -> {
                    totalProcessed.incrementAndGet();
                    consumer.accept(msg);
                    allProcessed.countDown();
                });
            };

            SQSListener listener = new SQSListener(mockSqsClient, WAIT_TIME_SECONDS, maxMsgs,
                    VALID_QUEUE_URL, testProcessor);

            when(mockSqsClient.receiveMessage(VALID_QUEUE_URL, maxMsgs, WAIT_TIME_SECONDS))
                    .thenReturn(messages)
                    .thenReturn(Collections.emptyList());

            Thread listenerThread = new Thread(() -> listener.startup());
            listenerThread.start();

            assertTrue(allProcessed.await(3, TimeUnit.SECONDS));

            listener.shutdown();
            listenerThread.join(2000);

            assertThat(totalProcessed.get()).isEqualTo(maxMsgs);
            verify(mockSqsClient, times(maxMsgs)).deleteMessage(eq(VALID_QUEUE_URL), anyString());
        }
    }
}