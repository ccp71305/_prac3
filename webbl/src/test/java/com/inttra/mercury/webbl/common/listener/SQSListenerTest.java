package com.inttra.mercury.webbl.common.listener;


import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.webbl.common.messaging.SQSClient;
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
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SQSListenerTest {

    private SQSClient sqsClient;
    private BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> taskProcessor;
    private SQSListener listener;

    @SuppressWarnings("unchecked")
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

    @SuppressWarnings("unchecked")
    @Test
    void pollAndExecute_shouldProcessMessages() throws Exception {
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getReceiptHandle()).thenReturn("handle");
        when(sqsClient.receiveMessage("queueUrl", 10, 5)).thenReturn(List.of(message));

        listener.pollAndExecute();

        verify(taskProcessor).accept(eq(List.of(message)), any());
    }

    @Test
    void pollAndExecute_shouldNotProcess_whenNoMessages() throws Exception {
        when(sqsClient.receiveMessage("queueUrl", 10, 5)).thenReturn(List.of());

        listener.pollAndExecute();

        verify(taskProcessor, never()).accept(anyList(), any());
    }

    @SuppressWarnings("unchecked")
    @Test
    void submitMessage_shouldDeleteMessage_whenProcessed() throws Exception {
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getReceiptHandle()).thenReturn("handle");
        AtomicBoolean deleted = new AtomicBoolean(false);

        BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> processor = (msgs, deleter) -> {
            msgs.forEach(deleter);
            deleted.set(true);
        };

        SQSListener testListener = new SQSListener(sqsClient, 1, 1, "queueUrl", processor);
        when(sqsClient.receiveMessage("queueUrl", 1, 1)).thenReturn(List.of(message));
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
}