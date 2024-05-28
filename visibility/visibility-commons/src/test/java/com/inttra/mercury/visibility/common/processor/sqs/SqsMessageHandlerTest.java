package com.inttra.mercury.visibility.common.processor.sqs;

import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughputExceededException;
import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SqsMessageHandlerTest {

    @Mocked
    private  SQSClient sqsClient;

    private SQSConfig sqsConfig;
    private ThreadPoolConfig threadPoolConfig;


    List<Message> messages = Arrays.asList(
            newSqsMessage("test-1"),
            newSqsMessage("test-2"),
            newSqsMessage("test-3"),
            newSqsMessage("test-4"),
            newSqsMessage("test-5"),
            newSqsMessage("test-6"),
            newSqsMessage("test-7"),
            newSqsMessage("test-8"),
            newSqsMessage("test-9"),
            newSqsMessage("test-10"));

    @Before
    public void setup() {
        sqsConfig = new SQSConfig();
        sqsConfig.setUrl("url");
        sqsConfig.setDlqUrl("dlq");
        sqsConfig.setMessagesPerRead(1);
        sqsConfig.setWaitInSeconds(0);

        threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreads(1);
        threadPoolConfig.setMaximumTasks(3);

    }

    @Test
    public void testValidRead() throws Exception {
        new Expectations() {{
            sqsClient.receiveMessage(anyString, anyInt, anyInt);
            result = messages;
        }};

        AtomicInteger counter = new AtomicInteger(0);
        Consumer<Message> task = (msg) -> {
            counter.incrementAndGet();
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                //do nothing
            }
        };
        SqsMessageHandler sqsMessageHandler = new SqsMessageHandler(
                sqsClient,
                sqsConfig,
                threadPoolConfig,
                task);

        Thread t = createHandlerThread(sqsMessageHandler);
        t.start();
        while(counter.get() < 3);
        sqsMessageHandler.stop();
        if (t.isAlive()) {
            t.interrupt();
        }

        // Only 3 messages were processed
        assertEquals(3, counter.get());

        new Verifications() {{
            // Only one call was made to SQS
            sqsClient.receiveMessage(anyString, anyInt, anyInt); times=1;
        }};
    }

    @Test
    public void testBlocking() throws Exception {
        // Only process one message at a time
        ThreadPoolConfig localThreadPoolConfig = new ThreadPoolConfig();
        localThreadPoolConfig.setThreads(1);
        localThreadPoolConfig.setMaximumTasks(1);

        AtomicInteger sqsCounter = new AtomicInteger(0);
        new Expectations() {{
            sqsClient.receiveMessage(anyString, anyInt, anyInt);
            result = Arrays.asList(newSqsMessage(String.valueOf(sqsCounter.incrementAndGet())));
        }};

        AtomicInteger counter = new AtomicInteger(0);
        Consumer<Message> task = (msg) -> {
            counter.incrementAndGet();
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                //do nothing
            }
        };
        SqsMessageHandler sqsMessageHandler = new SqsMessageHandler(
                sqsClient,
                sqsConfig,
                localThreadPoolConfig,
                task);

        Thread t = createHandlerThread(sqsMessageHandler);
        t.start();
        while(counter.get() < 1);
        sqsMessageHandler.stop();
        if (t.isAlive()) {
            t.interrupt();
        }

        // Only 1 messages was processed
        // due to processor speeds, it is possible to have more messages processed
        // before the stop command is taken into affect. This could be a brittle test
        assertTrue(counter.get()<=2);
        assertEquals(1, sqsCounter.get());

        new Verifications() {{
            // One read
            sqsClient.receiveMessage(anyString, anyInt, anyInt); times=1;

        }};
    }


    @Test
    public void testFailure() throws Exception {
        // Read one message, second in queue
        ThreadPoolConfig localThreadPoolConfig = new ThreadPoolConfig();
        localThreadPoolConfig.setThreads(1);
        localThreadPoolConfig.setMaximumTasks(2);

        AtomicInteger sqsCounter = new AtomicInteger(0);
        new Expectations() {{
            sqsClient.receiveMessage(anyString, anyInt, anyInt);
            result = Arrays.asList(newSqsMessage(String.valueOf(sqsCounter.incrementAndGet())));

            sqsClient.sendMessage(anyString, anyString);

        }};

        AtomicInteger counter = new AtomicInteger(0);
        Consumer<Message> task = (msg) -> {
            counter.incrementAndGet();
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                //do nothing
            }
            throw new RuntimeException("Mocked Error");
        };
        SqsMessageHandler sqsMessageHandler = new SqsMessageHandler(
                sqsClient,
                sqsConfig,
                threadPoolConfig,
                task);

        Thread t = createHandlerThread(sqsMessageHandler);
        t.start();
        while(counter.get() < 1);
        sqsMessageHandler.stop();
        if (t.isAlive()) {
            t.interrupt();
        }
        System.out.println("result = " + counter.get());
        assertEquals(1, sqsCounter.get());

    }

    @Test
    public void testProvisionedThroughputExceededException() throws Exception {
        // Read one message, second in queue
        ThreadPoolConfig localThreadPoolConfig = new ThreadPoolConfig();
        localThreadPoolConfig.setThreads(1);
        localThreadPoolConfig.setMaximumTasks(2);

        AtomicInteger sqsCounter = new AtomicInteger(0);
        new Expectations() {{
            sqsClient.receiveMessage(anyString, anyInt, anyInt);
            result = Arrays.asList(newSqsMessage(String.valueOf(sqsCounter.incrementAndGet())));
        }};

        Consumer<Message> task = (msg) -> {
            try {
                // Mimic processing something
                Thread.sleep(100);
                // Mock error condition
                throw new ProvisionedThroughputExceededException("provisioning error");
            } catch (Exception e) {
                Map<String, String> attributes = Objects.requireNonNullElse(msg.getAttributes(),
                        new HashMap<>());
                attributes.put(SqsMessageHandler.DO_NOT_DELETE_KEY, Boolean.TRUE.toString());
                attributes.put(SqsMessageHandler.DO_NO_SEND_TO_DLQ_KEY, Boolean.TRUE.toString());
                msg.setAttributes(attributes);
                throw new ProcessingException(e);
            }
        };

        SqsMessageHandler sqsMessageHandler = new SqsMessageHandler(
                sqsClient,
                sqsConfig,
                localThreadPoolConfig,
                task);

        Thread t = createHandlerThread(sqsMessageHandler);
        t.start();
        try {
            Thread.sleep(250);
        } catch(Exception e) {
            //do nothing
        }
        sqsMessageHandler.stop();
        if (t.isAlive()) {
            t.interrupt();
        }
        new Verifications() {{
            sqsClient.sendMessage(anyString, anyString); times = 0;
            sqsClient.deleteMessage(anyString, anyString); times = 0;
        }};

    }

    @Test
    public void testWebApplicationError() throws Exception {
        System.out.println("testWebApplicationError start");
        // Read one message, second in queue
        ThreadPoolConfig localThreadPoolConfig = new ThreadPoolConfig();
        localThreadPoolConfig.setThreads(1);
        localThreadPoolConfig.setMaximumTasks(2);

        AtomicInteger sqsCounter = new AtomicInteger(0);
        new Expectations() {{
            sqsClient.receiveMessage(anyString, anyInt, anyInt);
            result = Arrays.asList(newSqsMessage(String.valueOf(sqsCounter.incrementAndGet())));
        }};


        Consumer<Message> task = (msg) -> {
            try {
                // Mimic processing something
                Thread.sleep(15);
                System.out.println("Mocked and error - " + LocalDateTime.now());
                // Mock error condition
                throw new WebApplicationException("business validation error");
            } catch (Exception e) {
                Map<String, String> attributes = Objects.requireNonNullElse(msg.getAttributes(),
                        new HashMap<>());
                attributes.put(SqsMessageHandler.DO_NO_SEND_TO_DLQ_KEY, Boolean.TRUE.toString());
                msg.setAttributes(attributes);
                System.out.println("Set SQS attributes - " + LocalDateTime.now());
                throw new ProcessingException(e);
            }
        };

        SqsMessageHandler sqsMessageHandler = new SqsMessageHandler(
                sqsClient,
                sqsConfig,
                threadPoolConfig,
                task);

        Thread t = createHandlerThread(sqsMessageHandler);
        System.out.println("Starting thread - " + LocalDateTime.now());
        t.start();

        try {
            Thread.sleep(150);
        } catch(Exception e) {
            //do nothing
        }
        sqsMessageHandler.stop();
        System.out.println("Stopping thread - " + LocalDateTime.now());
        if (t.isAlive()) {
            t.interrupt();
        }
        System.out.println("Verifications - " + LocalDateTime.now());
        new Verifications() {{
            sqsClient.sendMessage(anyString, anyString); times = 0;
            sqsClient.deleteMessage(anyString, anyString);
        }};

    }

    private Message newSqsMessage(String body) {
        String id = UUID.randomUUID().toString();
        return new Message()
                .withMessageId(id)
                .withBody(body)
                .withReceiptHandle(id);
    }

    private Thread createHandlerThread(SqsMessageHandler sqsMessageHandler) {
        return new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    sqsMessageHandler.start();
                } catch (Exception e) {
                    // do nothing
                }
            }
        });
    }
}