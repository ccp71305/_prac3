package com.inttra.mercury.oceanschedules.process.common.listener;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SQSConfig;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.threading.model.ThreadPoolConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.ProcessingException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SqsThreadPoolListenerTest {
    @Mock
    SQSClient sqsClient;

    SQSConfig sqsConfig;
    ThreadPoolConfig threadPoolConfig;

    Consumer<Message> task;

    @Before
    public void setup() {
        sqsConfig = new SQSConfig();
        sqsConfig.setUrl("sqsUrl");
        sqsConfig.setDlqUrl("sqsDlq");
        sqsConfig.setMessagesPerRead(10);
        sqsConfig.setWaitInSeconds(10);
        sqsConfig.setNoMessageWaitIntervalInSeconds(1);
        sqsConfig.setNoMessageRetryCount(1);

        threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreadCount(1);
        threadPoolConfig.setMaximumTasks(2);
        threadPoolConfig.setKeepThreadAliveAfterExecutionInSeconds(0);

    }

    @Test
    public void noMessagesOneRetry() {
        AtomicInteger counter = new AtomicInteger(0);
        Consumer<Message> task = (message) -> {
            counter.incrementAndGet();
        };

        List<Message> sqsMessages = Collections.emptyList();
        when(sqsClient.receiveMessage(sqsConfig.getUrl(), sqsConfig.getMessagesPerRead(), sqsConfig.getWaitInSeconds()))
                .thenReturn(sqsMessages);

        SqsThreadPoolListener sqsThreadPoolListener = new SqsThreadPoolListener(
                sqsClient,
                sqsConfig,
                threadPoolConfig,
                task);
        sqsThreadPoolListener.start();
        verify(sqsClient, times(2)).receiveMessage(sqsConfig.getUrl(), sqsConfig.getMessagesPerRead(), sqsConfig.getWaitInSeconds());
    }

    @Test
    public void oneMessageThenNone() {
        AtomicInteger counter = new AtomicInteger(0);
        Consumer<Message> task = (message) -> {
            counter.incrementAndGet();
        };

        List<Message> sqsMessages1 = List.of(new Message().withMessageId("id1"));
        List<Message> sqsMessages2 = Collections.emptyList();
        when(sqsClient.receiveMessage(sqsConfig.getUrl(), sqsConfig.getMessagesPerRead(), sqsConfig.getWaitInSeconds()))
                .thenReturn(sqsMessages1, sqsMessages2, sqsMessages2);

        SqsThreadPoolListener sqsThreadPoolListener = new SqsThreadPoolListener(
                sqsClient,
                sqsConfig,
                threadPoolConfig,
                task);
        sqsThreadPoolListener.start();
        verify(sqsClient, times(3)).receiveMessage(sqsConfig.getUrl(), sqsConfig.getMessagesPerRead(), sqsConfig.getWaitInSeconds());
        assertEquals(1, counter.get());
    }

    @Test
    public void failedTask() {
        AtomicInteger counter = new AtomicInteger(0);
        Consumer<Message> task = (message) -> {
            throw new ProcessingException("mocked error");
        };

        List<Message> sqsMessages1 = List.of(new Message().withMessageId("id1").withReceiptHandle("handle"));
        List<Message> sqsMessages2 = Collections.emptyList();
        when(sqsClient.receiveMessage(sqsConfig.getUrl(), sqsConfig.getMessagesPerRead(), sqsConfig.getWaitInSeconds()))
                .thenReturn(sqsMessages1, sqsMessages2, sqsMessages2);

        SqsThreadPoolListener sqsThreadPoolListener = new SqsThreadPoolListener(
                sqsClient,
                sqsConfig,
                threadPoolConfig,
                task);
        sqsThreadPoolListener.start();
        verify(sqsClient, times(3)).receiveMessage(sqsConfig.getUrl(), sqsConfig.getMessagesPerRead(), sqsConfig.getWaitInSeconds());
        verify(sqsClient, times(1)).deleteMessage(eq(sqsConfig.getUrl()), anyString());
    }
}
