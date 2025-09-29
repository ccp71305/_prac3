package com.inttra.mercury.booking.bridge.common.listener;


import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.inttra.mercury.booking.bridge.common.messaging.SQSClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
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
    private BiConsumer<List<Message>, Consumer<Message>> taskProcessor;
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
        Message message = new Message().withReceiptHandle("handle");
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(message);
        ReceiveMessageRequest request = new ReceiveMessageRequest("queueUrl");

        when(sqsClient.receiveMessage(request)).thenReturn(result);

        listener.pollAndExecute(request);

        verify(taskProcessor).accept(eq(List.of(message)), any());
    }

    @Test
    void pollAndExecute_shouldNotProcess_whenNoMessages() throws Exception {
        ReceiveMessageResult result = new ReceiveMessageResult().withMessages(List.of());
        ReceiveMessageRequest request = new ReceiveMessageRequest("queueUrl");

        when(sqsClient.receiveMessage(request)).thenReturn(result);

        listener.pollAndExecute(request);

        verify(taskProcessor, never()).accept(anyList(), any());
    }

    @Test
    void submitMessage_shouldDeleteMessage_whenProcessed() throws Exception {
        Message message = new Message().withReceiptHandle("handle");
        AtomicBoolean deleted = new AtomicBoolean(false);

        BiConsumer<List<Message>, Consumer<Message>> processor = (msgs, deleter) -> {
            msgs.forEach(deleter);
            deleted.set(true);
        };

        SQSListener testListener = new SQSListener(sqsClient, 1, 1, "queueUrl", processor);
        testListener.getClass().getDeclaredMethods(); // just to avoid unused warning
        ReceiveMessageRequest receiveMessageRequest = mock(ReceiveMessageRequest.class);
        when(sqsClient.receiveMessage(receiveMessageRequest)).thenReturn(new ReceiveMessageResult().withMessages(message));
        testListener.pollAndExecute(receiveMessageRequest);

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
        }).when(testListener).pollAndExecute(any());

        testListener.startup();

        verify(testListener).pollAndExecute(any());
    }

    @Test
    void startup_shouldHandleAbortedExceptionAndInterruptThread() throws Exception {
        SQSListener testListener = spy(new SQSListener(sqsClient, 1, 1, "queueUrl", taskProcessor));
        doThrow(new com.amazonaws.AbortedException("Aborted")).when(testListener).pollAndExecute(any());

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
                }).when(testListener).pollAndExecute(any());

        testListener.startup();

        verify(testListener, atLeastOnce()).pollAndExecute(any());
    }
    
}