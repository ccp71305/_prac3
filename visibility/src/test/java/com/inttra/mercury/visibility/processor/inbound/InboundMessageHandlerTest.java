package com.inttra.mercury.visibility.processor.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.config.SQSConfig;
import com.inttra.mercury.visibility.config.ThreadPoolConfig;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class InboundMessageHandlerTest {
    class MockInboundProcessor extends InboundProcessor{
        private AtomicInteger counter = new AtomicInteger();
        private int sleepInMilliSec = 1000;
        public boolean interrupted = false;

        @Override
        public void process(Message sqsMessage) throws InboundProcessException {
            counter.incrementAndGet();
            try {
                Thread.sleep(sleepInMilliSec);
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        public int getCounter() {
            return counter.get();
        }
        public void setSleepInMilliSec(int sleepInMilliSec) {
            this.sleepInMilliSec = sleepInMilliSec;
        }
    }
    @Mocked
    private SQSClient sqsClient;

    private MockInboundProcessor inboundProcessor = new MockInboundProcessor();

    private SQSConfig sqsConfig;
    private ThreadPoolConfig threadPoolConfig;
    private InboundMessageHandler inboundMessageHandler;

    @Before
    public void setup() {
        sqsConfig = new SQSConfig();
        sqsConfig.setInputUrl("in");
        sqsConfig.setMessagesPerRead(6);
        sqsConfig.setInputUrlDLQ("inDLQ");
        sqsConfig.setOutputUrl("out");
        sqsConfig.setWaitInSeconds(4);
        threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreads(2);
        threadPoolConfig.setMaximumTasks(4);

        inboundMessageHandler = new InboundMessageHandler(sqsClient, inboundProcessor, sqsConfig, threadPoolConfig);
    }

    /**
     * Thread Pool is defined with 2 threads and 4 tasks
     * Thread Pool will block when 5th task is added, until one of the threads are free
     *  After each task is started, a counter is incremented
     *  When the counter reaches 3, the listener is interrupted.
     */
    @Test
    public void longRunningProcess() {
        List<Message> messages = createMessageList(7);

        new Expectations() {{
            sqsClient.receiveMessage(anyString, anyInt, anyInt);
            result = messages;
            sqsClient.deleteMessage(anyString, anyString);
            result = null;
        }};

        // Simulate listener
        Thread listener = new Thread( () -> { inboundMessageHandler.start(); } );
        listener.start();

        // Stop after processing 2 messages
        while (inboundProcessor.getCounter() < 3);
        inboundMessageHandler.stop();
System.out.println(inboundProcessor.getCounter());
        new Verifications() {{
            inboundProcessor.process((Message)any); maxTimes = 13;
        }};
    }

    /**
     * Thread Pool is defined with 2 threads and 4 tasks
     * Thread Pool will block when 5th task is added, until one of the threads are free
     *  After each task is started, a counter is incremented
     *  When the counter reaches 4, the listener is interrupted.
     */
    @Test
    public void manySqsReads() {
        List<Message> messages = createMessageList(2);

        new Expectations() {{
            sqsClient.receiveMessage(anyString, anyInt, anyInt);
            result = messages;
            sqsClient.deleteMessage(anyString, anyString);
            result = null;
        }};

        // Simulate listener
        Thread listener = new Thread( () -> { inboundMessageHandler.start(); } );
        listener.start();

        // Stop after processing 2 messages
        while (inboundProcessor.getCounter() < 4);
        inboundMessageHandler.stop();

        new Verifications() {{
            sqsClient.receiveMessage(anyString, anyInt, anyInt); maxTimes = 3;
            inboundProcessor.process((Message)any); maxTimes = 4;
        }};
    }

    private Message createMessage() {
        Message message = new Message();
        message.setReceiptHandle(UUID.randomUUID().toString());
        message.setBody("Can be JSON");
        return message;
    }

    private List<Message> createMessageList(int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> createMessage())
                .collect(Collectors.toList());
    }

}