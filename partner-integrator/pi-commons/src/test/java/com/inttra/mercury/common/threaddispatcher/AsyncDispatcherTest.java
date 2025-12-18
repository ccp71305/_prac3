package com.inttra.mercury.common.threaddispatcher;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.common.task.Task;
import com.inttra.mercury.common.task.TaskFactory;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AsyncDispatcherTest {

    @Mock
    private TaskFactory taskFactory;

    @Mock
    private Task task;

    private AsyncDispatcher dispatcher;

    private static final int WORKER_THREADS = 5;

    @BeforeEach
    void setUp() {
        dispatcher = new AsyncDispatcher(taskFactory, WORKER_THREADS);
    }

    @Test
    void testConstructor() {
        assertNotNull(dispatcher);
        assertEquals(WORKER_THREADS, dispatcher.getIdleThreadCount());
    }

    @Test
    void testGetIdleThreadCount_Initial() {
        assertEquals(WORKER_THREADS, dispatcher.getIdleThreadCount());
    }

    @Test
    void testSubmit_SingleMessage() throws Exception {
        Message message = createMessage("msg-1", "body-1");
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

        when(taskFactory.getTask(message)).thenReturn(task);
        doNothing().when(task).execute(message, queueUrl);

        List<Message> messages = Collections.singletonList(message);
        dispatcher.submit(messages, queueUrl);

        // Give time for async execution
        Thread.sleep(200);

        verify(taskFactory).getTask(message);
        verify(task).execute(message, queueUrl);
    }

    @Test
    void testSubmit_MultipleMessages() throws Exception {
        Message msg1 = createMessage("msg-1", "body-1");
        Message msg2 = createMessage("msg-2", "body-2");
        Message msg3 = createMessage("msg-3", "body-3");
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

        when(taskFactory.getTask(any(Message.class))).thenReturn(task);
        doNothing().when(task).execute(any(Message.class), eq(queueUrl));

        List<Message> messages = Arrays.asList(msg1, msg2, msg3);
        dispatcher.submit(messages, queueUrl);

        // Give time for async execution
        Thread.sleep(300);

        verify(taskFactory, times(3)).getTask(any(Message.class));
        verify(task, times(3)).execute(any(Message.class), eq(queueUrl));
    }

    @Test
    void testSubmit_EmptyList() {
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

        dispatcher.submit(Collections.emptyList(), queueUrl);

        verifyNoInteractions(taskFactory);
        verifyNoInteractions(task);
    }

    @Test
    void testSubmit_ExceptionInTaskExecution() throws Exception {
        Message message = createMessage("msg-1", "body-1");
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

        when(taskFactory.getTask(message)).thenReturn(task);
        doThrow(new RuntimeException("Task execution failed")).when(task).execute(message, queueUrl);

        List<Message> messages = Collections.singletonList(message);
        dispatcher.submit(messages, queueUrl);

        // Give time for async execution
        Thread.sleep(200);

        verify(taskFactory).getTask(message);
        verify(task).execute(message, queueUrl);
        // Dispatcher should handle exception gracefully
        assertEquals(WORKER_THREADS, dispatcher.getIdleThreadCount());
    }

    @Test
    void testSubmit_ExceptionInTaskFactoryGetTask() throws Exception {
        Message message = createMessage("msg-1", "body-1");
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

        when(taskFactory.getTask(message)).thenThrow(new RuntimeException("TaskFactory failed"));

        List<Message> messages = Collections.singletonList(message);
        dispatcher.submit(messages, queueUrl);

        // Give time for async execution
        Thread.sleep(200);

        verify(taskFactory).getTask(message);
        verifyNoInteractions(task);
        // Semaphore should be released
        assertEquals(WORKER_THREADS, dispatcher.getIdleThreadCount());
    }

    @Test
    void testSubmit_ExceptionInExecute() {
        Message message = createMessage("msg-1", "body-1");
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

        // Don't stub anything - we're testing the exception handling in submit method itself
        // This test ensures submit catches exceptions and doesn't propagate them

        List<Message> messages = Collections.singletonList(message);

        // This should not throw exception - it should be caught and logged
        assertDoesNotThrow(() -> dispatcher.submit(messages, queueUrl));
    }

    @Test
    void testGetIdleThreadCount_AfterSubmit() throws Exception {
        Message message = createMessage("msg-1", "body-1");
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

        CountDownLatch latch = new CountDownLatch(1);

        when(taskFactory.getTask(message)).thenReturn(task);
        doAnswer(invocation -> {
            latch.await(2, TimeUnit.SECONDS);
            return null;
        }).when(task).execute(message, queueUrl);

        List<Message> messages = Collections.singletonList(message);
        dispatcher.submit(messages, queueUrl);

        // Give time for task to start
        Thread.sleep(100);

        // One thread should be busy
        assertTrue(dispatcher.getIdleThreadCount() < WORKER_THREADS);
        assertTrue(dispatcher.getIdleThreadCount() >= 0);

        // Release the latch
        latch.countDown();

        // Give time for thread to complete
        Thread.sleep(200);

        // All threads should be idle again
        assertEquals(WORKER_THREADS, dispatcher.getIdleThreadCount());
    }

    @Test
    void testGetIdleThreadCount_AllThreadsBusy() throws Exception {
        CountDownLatch startLatch = new CountDownLatch(WORKER_THREADS);
        CountDownLatch finishLatch = new CountDownLatch(1);

        when(taskFactory.getTask(any(Message.class))).thenReturn(task);
        doAnswer(invocation -> {
            startLatch.countDown();
            finishLatch.await(3, TimeUnit.SECONDS);
            return null;
        }).when(task).execute(any(Message.class), any(String.class));

        List<Message> messages = new ArrayList<>();
        for (int i = 0; i < WORKER_THREADS; i++) {
            messages.add(createMessage("msg-" + i, "body-" + i));
        }

        dispatcher.submit(messages, "test-queue");

        // Wait for all threads to start
        assertTrue(startLatch.await(2, TimeUnit.SECONDS));

        // All threads should be busy
        assertEquals(0, dispatcher.getIdleThreadCount());

        // Release threads
        finishLatch.countDown();

        // Give time for threads to complete
        Thread.sleep(300);

        // All threads should be idle again
        assertEquals(WORKER_THREADS, dispatcher.getIdleThreadCount());
    }

    @Test
    void testWork_Success() throws Exception {
        Message message = createMessage("msg-1", "body-1");
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

        when(taskFactory.getTask(message)).thenReturn(task);
        doNothing().when(task).execute(message, queueUrl);

        // Call work directly (package-private method)
        dispatcher.work(message, queueUrl);

        verify(taskFactory).getTask(message);
        verify(task).execute(message, queueUrl);
    }

    @Test
    void testWork_ExceptionHandling() throws Exception {
        Message message = createMessage("msg-1", "body-1");
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";

        when(taskFactory.getTask(message)).thenThrow(new RuntimeException("Work failed"));

        // Should not throw exception - should be caught and logged
        assertDoesNotThrow(() -> dispatcher.work(message, queueUrl));

        verify(taskFactory).getTask(message);
        verifyNoInteractions(task);
    }

    @Test
    void testExecute_Success() throws Exception {
        Message message = createMessage("msg-1", "body-1");
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789/test-queue";
        TaskMessage taskMessage = new TaskMessage(message, queueUrl);

        when(taskFactory.getTask(message)).thenReturn(task);
        doNothing().when(task).execute(message, queueUrl);

        // Call execute directly (package-private method)
        dispatcher.execute(taskMessage);

        // Give time for async execution
        Thread.sleep(200);

        verify(taskFactory).getTask(message);
        verify(task).execute(message, queueUrl);
    }

    @Test
    void testSubmit_ManyMessages() throws Exception {
        int messageCount = 20;
        AtomicInteger executionCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(messageCount);

        when(taskFactory.getTask(any(Message.class))).thenReturn(task);
        doAnswer(invocation -> {
            executionCount.incrementAndGet();
            latch.countDown();
            return null;
        }).when(task).execute(any(Message.class), any(String.class));

        List<Message> messages = new ArrayList<>();
        for (int i = 0; i < messageCount; i++) {
            messages.add(createMessage("msg-" + i, "body-" + i));
        }

        dispatcher.submit(messages, "test-queue");

        // Wait for all tasks to complete
        assertTrue(latch.await(5, TimeUnit.SECONDS));

        assertEquals(messageCount, executionCount.get());
        assertEquals(WORKER_THREADS, dispatcher.getIdleThreadCount());
    }

    @Test
    void testConcurrentSubmits() throws Exception {
        CountDownLatch latch = new CountDownLatch(10);

        when(taskFactory.getTask(any(Message.class))).thenReturn(task);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(task).execute(any(Message.class), any(String.class));

        // Submit from multiple threads
        Thread t1 = new Thread(() -> {
            List<Message> messages = Arrays.asList(
                createMessage("t1-msg-1", "body-1"),
                createMessage("t1-msg-2", "body-2")
            );
            dispatcher.submit(messages, "queue-1");
        });

        Thread t2 = new Thread(() -> {
            List<Message> messages = Arrays.asList(
                createMessage("t2-msg-1", "body-1"),
                createMessage("t2-msg-2", "body-2"),
                createMessage("t2-msg-3", "body-3")
            );
            dispatcher.submit(messages, "queue-2");
        });

        Thread t3 = new Thread(() -> {
            List<Message> messages = Arrays.asList(
                createMessage("t3-msg-1", "body-1"),
                createMessage("t3-msg-2", "body-2"),
                createMessage("t3-msg-3", "body-3"),
                createMessage("t3-msg-4", "body-4"),
                createMessage("t3-msg-5", "body-5")
            );
            dispatcher.submit(messages, "queue-3");
        });

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        // Wait for all tasks to complete
        assertTrue(latch.await(3, TimeUnit.SECONDS));

        // All threads should be idle
        assertEquals(WORKER_THREADS, dispatcher.getIdleThreadCount());
    }

    @Test
    void testConstructor_WithDifferentWorkerThreads() {
        AsyncDispatcher dispatcher1 = new AsyncDispatcher(taskFactory, 1);
        assertEquals(1, dispatcher1.getIdleThreadCount());

        AsyncDispatcher dispatcher10 = new AsyncDispatcher(taskFactory, 10);
        assertEquals(10, dispatcher10.getIdleThreadCount());

        AsyncDispatcher dispatcher100 = new AsyncDispatcher(taskFactory, 100);
        assertEquals(100, dispatcher100.getIdleThreadCount());
    }

    // Helper method to create SQS Message
    private Message createMessage(String messageId, String body) {
        Message message = new Message();
        message.setMessageId(messageId);
        message.setBody(body);
        message.setReceiptHandle("receipt-handle-" + messageId);
        return message;
    }
}

