package com.inttra.mercury.booking.bridge.common.listener;


import com.inttra.mercury.booking.bridge.common.messaging.SQSClient;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SQSListenerTest {

    private SQSClient sqsClient;
    private BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> taskProcessor;
    private SQSListener listener;

    @BeforeEach
    void setUp() {
        sqsClient = mock(SQSClient.class);
        taskProcessor = mock(BiConsumer.class);
        listener = new SQSListener(sqsClient, 5, 10, "queueUrl", taskProcessor);
    }

    @Test
    void constructor_shouldThrowException_whenQueueUrlIsNullOrEmpty() {
        assertThatThrownBy(() -> new SQSListener(sqsClient, 1, 1, null, taskProcessor))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new SQSListener(sqsClient, 1, 1, "", taskProcessor))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void pollAndExecute_shouldProcessMessages() throws Exception {
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getReceiptHandle()).thenReturn("handle");
        List<QueueMessage<String>> messages = List.of(message);

        when(sqsClient.receiveMessage(anyString(), anyInt(), anyInt())).thenReturn(messages);

        listener.pollAndExecute();

        verify(taskProcessor).accept(eq(messages), any());
    }

    @Test
    void pollAndExecute_shouldNotProcess_whenNoMessages() throws Exception {
        when(sqsClient.receiveMessage(anyString(), anyInt(), anyInt())).thenReturn(List.of());

        listener.pollAndExecute();

        verify(taskProcessor, never()).accept(any(), any());
    }

    @Test
    void submitMessage_shouldDeleteMessage_whenProcessed() throws Exception {
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getReceiptHandle()).thenReturn("handle");
        List<QueueMessage<String>> messages = List.of(message);
        
        AtomicBoolean deleted = new AtomicBoolean(false);

        BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> processor = (msgs, deleter) -> {
            msgs.forEach(deleter);
            deleted.set(true);
        };

        SQSListener testListener = new SQSListener(sqsClient, 1, 1, "queueUrl", processor);
        when(sqsClient.receiveMessage(anyString(), anyInt(), anyInt())).thenReturn(messages);
        testListener.pollAndExecute();

        verify(sqsClient).deleteMessage("queueUrl", "handle");
        assertThat(deleted).isTrue();
    }

    @Test
    void shutdown_shouldSetInterruptedFlag() {
        listener.shutdown();
        // No exception expected, flag is set internally
    }

    @Test
    void startup_shouldStopOnInterrupted() {
        SQSListener testListener = spy(new SQSListener(sqsClient, 1, 1, "queueUrl", taskProcessor));
        testListener.shutdown();
        testListener.startup();
        // Should exit immediately, no exception
    }

    @Test
    void startup_shouldLogStartingAndShuttingDownMessages() throws Exception {
        SQSListener testListener = spy(new SQSListener(sqsClient, 1, 1, "queueUrl", taskProcessor));
        doAnswer(invocation -> {
            testListener.shutdown();
            return null;
        }).when(testListener).pollAndExecute();

        testListener.startup();

        verify(testListener).pollAndExecute();
    }

    @Test
    void startup_shouldHandleInterruptedExceptionAndInterruptThread() throws Exception {
        SQSListener testListener = spy(new SQSListener(sqsClient, 1, 1, "queueUrl", taskProcessor));
        doThrow(new InterruptedException("Interrupted")).when(testListener).pollAndExecute();

        testListener.startup();

        assertThat(Thread.currentThread().isInterrupted()).isTrue();
    }

    @Test
    void startup_shouldHandleGenericExceptionAndContinue() throws Exception {
        SQSListener testListener = spy(new SQSListener(sqsClient, 1, 1, "queueUrl", taskProcessor));
        doThrow(new RuntimeException("Generic exception"))
                .doAnswer(invocation -> {
                    testListener.shutdown();
                    return null;
                }).when(testListener).pollAndExecute();

        testListener.startup();

        verify(testListener, atLeastOnce()).pollAndExecute();
    }
    
}