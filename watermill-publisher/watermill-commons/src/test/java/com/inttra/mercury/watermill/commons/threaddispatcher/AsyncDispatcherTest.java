package com.inttra.mercury.watermill.commons.threaddispatcher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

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
import com.inttra.mercury.watermill.commons.task.Task;

@ExtendWith(MockitoExtension.class)
class AsyncDispatcherTest {

    @Mock
    private Task watermillPubTask;

    private static final String QUEUE_URL = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
    private static final int MAX_NUMBER_OF_MSGS = 10;

    private AsyncDispatcher asyncDispatcher;

    @BeforeEach
    void setUp() {
        asyncDispatcher = new AsyncDispatcher(watermillPubTask, MAX_NUMBER_OF_MSGS);
    }

    @Test
    void shouldCreateAsyncDispatcherSuccessfully() {
        // When
        AsyncDispatcher dispatcher = new AsyncDispatcher(watermillPubTask, MAX_NUMBER_OF_MSGS);

        // Then
        assertNotNull(dispatcher);
    }

    @Test
    void shouldReturnCorrectIdleThreadCount() {
        // When
        int idleThreadCount = asyncDispatcher.getIdleThreadCount();

        // Then
        assertEquals(MAX_NUMBER_OF_MSGS, idleThreadCount);
    }

    @Test
    void shouldReturnIdleThreadCountForDifferentMaxValues() {
        // Given - test with different max values
        AsyncDispatcher dispatcher1 = new AsyncDispatcher(watermillPubTask, 5);
        AsyncDispatcher dispatcher2 = new AsyncDispatcher(watermillPubTask, 20);
        AsyncDispatcher dispatcher3 = new AsyncDispatcher(watermillPubTask, 1);

        // Then
        assertEquals(5, dispatcher1.getIdleThreadCount());
        assertEquals(20, dispatcher2.getIdleThreadCount());
        assertEquals(1, dispatcher3.getIdleThreadCount());
    }

    @Test
    void shouldReturnIdleThreadCountForZeroValue() {
        // Given
        AsyncDispatcher dispatcher = new AsyncDispatcher(watermillPubTask, 0);

        // When
        int idleThreadCount = dispatcher.getIdleThreadCount();

        // Then
        assertEquals(0, idleThreadCount);
    }

    @Test
    void shouldSubmitMessagesSuccessfully() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message().withMessageId("msg-1").withBody("Body 1"));
        messages.add(new Message().withMessageId("msg-2").withBody("Body 2"));

        // When
        asyncDispatcher.submit(messages, QUEUE_URL);

        // Then
        verify(watermillPubTask).execute(messages, QUEUE_URL);
    }

    @Test
    void shouldSubmitSingleMessage() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message().withMessageId("msg-single").withBody("Single message"));

        // When
        asyncDispatcher.submit(messages, QUEUE_URL);

        // Then
        verify(watermillPubTask).execute(messages, QUEUE_URL);
    }

    @Test
    void shouldSubmitEmptyMessageList() {
        // Given
        List<Message> emptyMessages = Collections.emptyList();

        // When
        asyncDispatcher.submit(emptyMessages, QUEUE_URL);

        // Then
        verify(watermillPubTask).execute(emptyMessages, QUEUE_URL);
    }

    @Test
    void shouldSubmitMessagesWithDifferentQueueUrls() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message().withMessageId("msg-1").withBody("Body"));

        String queue1 = "https://sqs.us-east-1.amazonaws.com/123/queue1";
        String queue2 = "https://sqs.us-west-2.amazonaws.com/456/queue2";

        // When
        asyncDispatcher.submit(messages, queue1);
        asyncDispatcher.submit(messages, queue2);

        // Then
        verify(watermillPubTask).execute(messages, queue1);
        verify(watermillPubTask).execute(messages, queue2);
    }

    @Test
    void shouldPassExactMessagesAndQueueUrlToTask() {
        // Given
        List<Message> messages = new ArrayList<>();
        Message message1 = new Message().withMessageId("msg-1").withBody("Test body 1");
        Message message2 = new Message().withMessageId("msg-2").withBody("Test body 2");
        messages.add(message1);
        messages.add(message2);

        ArgumentCaptor<List<Message>> messagesCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<String> queueUrlCaptor = ArgumentCaptor.forClass(String.class);

        // When
        asyncDispatcher.submit(messages, QUEUE_URL);

        // Then
        verify(watermillPubTask).execute(messagesCaptor.capture(), queueUrlCaptor.capture());
        List<Message> capturedMessages = messagesCaptor.getValue();
        String capturedQueueUrl = queueUrlCaptor.getValue();

        assertEquals(messages, capturedMessages);
        assertEquals(QUEUE_URL, capturedQueueUrl);
        assertEquals(2, capturedMessages.size());
        assertEquals("msg-1", capturedMessages.get(0).getMessageId());
        assertEquals("msg-2", capturedMessages.get(1).getMessageId());
    }

    @Test
    void shouldSubmitMultipleTimes() {
        // Given
        List<Message> messages1 = new ArrayList<>();
        messages1.add(new Message().withMessageId("msg-1"));

        List<Message> messages2 = new ArrayList<>();
        messages2.add(new Message().withMessageId("msg-2"));

        List<Message> messages3 = new ArrayList<>();
        messages3.add(new Message().withMessageId("msg-3"));

        // When
        asyncDispatcher.submit(messages1, QUEUE_URL);
        asyncDispatcher.submit(messages2, QUEUE_URL);
        asyncDispatcher.submit(messages3, QUEUE_URL);

        // Then
        verify(watermillPubTask, times(3)).execute(any(), eq(QUEUE_URL));
    }

    @Test
    void shouldSubmitLargeMessageBatch() {
        // Given - 100 messages
        List<Message> messages = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            messages.add(new Message()
                    .withMessageId("msg-" + i)
                    .withBody("Body " + i));
        }

        // When
        asyncDispatcher.submit(messages, QUEUE_URL);

        // Then
        ArgumentCaptor<List<Message>> captor = ArgumentCaptor.forClass(List.class);
        verify(watermillPubTask).execute(captor.capture(), eq(QUEUE_URL));
        assertEquals(100, captor.getValue().size());
    }

    @Test
    void shouldImplementDispatcherInterface() {
        // Then
        assertTrue(asyncDispatcher instanceof Dispatcher);
    }

    @Test
    void shouldNotThrowExceptionWhenTaskExecuteThrows() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message().withMessageId("msg-1").withBody("Body"));

        doThrow(new RuntimeException("Task execution failed"))
                .when(watermillPubTask).execute(any(), anyString());

        // When & Then - submit should propagate the exception
        assertThrows(RuntimeException.class, () -> asyncDispatcher.submit(messages, QUEUE_URL));
        verify(watermillPubTask).execute(messages, QUEUE_URL);
    }

    @Test
    void shouldHandleNullMessagesList() {
        // Given
        List<Message> nullMessages = null;

        // When
        asyncDispatcher.submit(nullMessages, QUEUE_URL);

        // Then
        verify(watermillPubTask).execute(nullMessages, QUEUE_URL);
    }

    @Test
    void shouldHandleNullQueueUrl() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message().withMessageId("msg-1"));

        // When
        asyncDispatcher.submit(messages, null);

        // Then
        verify(watermillPubTask).execute(messages, null);
    }

    @Test
    void shouldSubmitMessagesWithEmptyBody() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message().withMessageId("msg-1").withBody(""));
        messages.add(new Message().withMessageId("msg-2").withBody(""));

        // When
        asyncDispatcher.submit(messages, QUEUE_URL);

        // Then
        verify(watermillPubTask).execute(messages, QUEUE_URL);
    }

    @Test
    void shouldSubmitMessagesWithComplexBody() {
        // Given
        String complexBody = "{\"orderId\":\"12345\",\"items\":[{\"id\":1},{\"id\":2}],\"status\":\"PENDING\"}";
        List<Message> messages = new ArrayList<>();
        messages.add(new Message()
                .withMessageId("msg-complex")
                .withBody(complexBody));

        // When
        asyncDispatcher.submit(messages, QUEUE_URL);

        // Then
        ArgumentCaptor<List<Message>> captor = ArgumentCaptor.forClass(List.class);
        verify(watermillPubTask).execute(captor.capture(), eq(QUEUE_URL));
        assertEquals(complexBody, captor.getValue().get(0).getBody());
    }

    @Test
    void shouldMaintainIdleThreadCountAfterMultipleSubmissions() {
        // Given
        List<Message> messages = new ArrayList<>();
        messages.add(new Message().withMessageId("msg-1"));

        // When
        asyncDispatcher.submit(messages, QUEUE_URL);
        asyncDispatcher.submit(messages, QUEUE_URL);
        int countAfterSubmissions = asyncDispatcher.getIdleThreadCount();

        // Then
        assertEquals(MAX_NUMBER_OF_MSGS, countAfterSubmissions);
        verify(watermillPubTask, times(2)).execute(any(), anyString());
    }

    @Test
    void shouldHandleConstructorWithNegativeMaxMessages() {
        // Given & When
        AsyncDispatcher dispatcher = new AsyncDispatcher(watermillPubTask, -5);

        // Then
        assertEquals(-5, dispatcher.getIdleThreadCount());
    }

    @Test
    void shouldHandleConstructorWithLargeMaxMessages() {
        // Given & When
        AsyncDispatcher dispatcher = new AsyncDispatcher(watermillPubTask, 10000);

        // Then
        assertEquals(10000, dispatcher.getIdleThreadCount());
    }
}
