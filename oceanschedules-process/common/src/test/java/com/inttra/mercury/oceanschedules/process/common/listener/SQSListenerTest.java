package com.inttra.mercury.oceanschedules.process.common.listener;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class SQSListenerTest {
    @Mocked
    private SQSClient sqs;

    @Mocked
    private AmazonSQS amazonSQS;

    @Mocked
    private Consumer<List<Message>> taskProcessor;

    private final int waitTimeSeconds = 3;
    private final String queueUrl = "url";
    private final int maxNumberOfMessages = 2;
    private final boolean exitOnEmptyQueue = true;

    /**
     * Test constructor without limit
     */
    @Test
    public void testConstructorWithoutLimit() {
        System.out.println("testConstructorWithoutLimit");
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor);
        boolean actualExitOnEmptyQueue = Deencapsulation.getField(sqsListener, "exitOnEmptyQueue");
        assertTrue(!actualExitOnEmptyQueue);
    }


    /**
     * Test constructor with limit
     */
    @Test
    public void testConstructorWithLimit() {
        System.out.println("testConstructorWithLimit");
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, exitOnEmptyQueue);
        boolean actualExitOnEmptyQueue = Deencapsulation.getField(sqsListener, "exitOnEmptyQueue");
        assertTrue(actualExitOnEmptyQueue);
    }

    /**
     * Test constructor without URL - throws exception
     */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithoutURL() {
        System.out.println("testConstructorWithoutURL");
        new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, null, taskProcessor, exitOnEmptyQueue);
    }

    /**
     * Test isStop - shutdown invoked
     */
    @Test
    public void testIsStopShutdownInvoked() {
        System.out.println("testIsStopShutdownInvoked");
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, exitOnEmptyQueue);
        sqsListener.shutdown();
        boolean shutdown = Deencapsulation.invoke(sqsListener, "isStop");
        assertTrue(shutdown);
    }

    /**
     * Test isStop - shutdown not invoked
     */
    @Test
    public void testIsStopShutdownNotInvoked() {
        System.out.println("testIsStopShutdownNotInvoked");
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, exitOnEmptyQueue);
        boolean shutdown = Deencapsulation.invoke(sqsListener, "isStop");
        assertTrue(!shutdown);
    }

    /**
     * Test submitMessage - messages are empty and exitOnEmptyQueue = true
     */
    @Test
    public void testSubmitMessageWithEmptyListExitTrue() {
        System.out.println("testSubmitMessageWithEmptyListExitTrue");
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, exitOnEmptyQueue);
        List<Message> messages = new ArrayList<>();
        Deencapsulation.invoke(sqsListener, "submitMessage", messages);
        boolean result = Deencapsulation.invoke(sqsListener, "isStop");
        assertTrue(result);
    }

    /**
     * Test submitMessage - messages are empty and exitOnEmptyQueue = false
     */
    @Test
    public void testSubmitMessageWithEmptyListExitFalse() {
        System.out.println("testSubmitMessageWithEmptyListExitFalse");
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor);
        List<Message> messages = new ArrayList<>();
        boolean result = Deencapsulation.invoke(sqsListener, "isStop");
        assertTrue(!result);
    }

    /**
     * Test submitMessage - messages are valid
     */
    @Test
    public void testSubmitMessage() {
        System.out.println("testSubmitMessage");
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, exitOnEmptyQueue);
        List<Message> messages = new ArrayList<>();
        messages.add(new Message());
        Deencapsulation.invoke(sqsListener, "submitMessage", messages);
        new Verifications() {{
            taskProcessor.accept(messages); times = 1;
            sqs.deleteMessage(queueUrl, anyString); times = 1;
        }};
    }

    /**
     * Test pollAndExecute - SQS Client throws an Exception
     */
    @Test(expected = Exception.class)
    public void testPollAndExecuteWithException(@Mocked ReceiveMessageRequest receiveMessageRequest) {
        System.out.println("testPollAndExecuteWithException");
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, exitOnEmptyQueue);
        new Expectations() {{ // an "expectation block"
            sqs.receiveMessage(receiveMessageRequest); result = new Exception("Faked error");
        }};
        Deencapsulation.invoke(sqsListener, "pollAndExecute", receiveMessageRequest);
    }

    /**
     * Test pollAndExecute - SQS Client return messages
     */
    @Test
    public void testPollAndExecute(@Mocked ReceiveMessageRequest receiveMessageRequest,
                                   @Mocked ReceiveMessageResult receiveMessageResult) {
        System.out.println("testPollAndExecute");
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, exitOnEmptyQueue);
        List<Message> messages = new ArrayList<>();
        messages.add(new Message());

        new Expectations() {{
            sqs.receiveMessage(receiveMessageRequest); result = receiveMessageResult;
            receiveMessageResult.getMessages(); result = messages;
        }};
        Deencapsulation.invoke(sqsListener, "pollAndExecute", receiveMessageRequest);
        new Verifications() {{
            taskProcessor.accept(messages); times = 1;
            sqs.deleteMessage(queueUrl, anyString); times = 1;
        }};
    }

    /**
     * Test startup whn exitOnEmptyQueue = false
     */
    @Test
    public void testStartupFalseExitOnEmptyQueue(@Mocked ReceiveMessageRequest receiveMessageRequest,
                                                 @Mocked ReceiveMessageResult receiveMessageResult) throws InterruptedException{
        System.out.println("PB: testStartupFalseExitOnEmptyQueue");
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor);
        List<Message> messages = new ArrayList<>();
        messages.add(new Message());

        new Expectations() {{
            sqs.receiveMessage(receiveMessageRequest);
            result = receiveMessageResult;
            receiveMessageResult.getMessages();
            result = messages;
        }};

        Thread testRunner = new Thread(new Runnable() {
            @Override
            public void run() {
                sqsListener.startup();
            }
        });
        testRunner.start();
        Thread.sleep(150);
        sqsListener.shutdown();

        new Verifications() {{
            sqs.receiveMessage((ReceiveMessageRequest) any);
            taskProcessor.accept((List<Message>)any);
            sqs.deleteMessage(anyString, anyString);
        }};
    }

    /**
     * Test startup whn exitOnEmptyQueue = true
     */
    @Test
    public void testStartupTrueExitOnEmptyQueue(@Mocked ReceiveMessageRequest receiveMessageRequest,
                                                @Mocked ReceiveMessageResult receiveMessageResult) throws InterruptedException{
        System.out.println("PB: testStartupTrueExitOnEmptyQueue");
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, exitOnEmptyQueue);
        List<Message> messages = new ArrayList<>();
        messages.add(new Message());

        new Expectations() {{
            sqs.receiveMessage((ReceiveMessageRequest) any); result = receiveMessageResult;
            receiveMessageResult.getMessages(); result = messages;
        }};

        Thread testRunner = new Thread(new Runnable() {
            @Override
            public void run() {
                sqsListener.startup();
            }
        });
        testRunner.start();
        Thread.sleep(100);
        sqsListener.shutdown();

        new Verifications() {{
            sqs.receiveMessage((ReceiveMessageRequest) any);
            taskProcessor.accept((List<Message>)any);
            sqs.deleteMessage(anyString, anyString);
        }};
    }
}