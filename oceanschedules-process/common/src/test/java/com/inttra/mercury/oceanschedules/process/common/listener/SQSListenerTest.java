package com.inttra.mercury.oceanschedules.process.common.listener;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SQSListenerTest {
    @Mocked
    private SQSClient sqs;

    @Mocked
    private AmazonSQS amazonSQS;

    @Mocked
    private Consumer<List<Message>> taskProcessor;

    private SQSListener sqsListener;

    private final int waitTimeSeconds = 1;
    private final String queueUrl = "url";
    private final int maxNumberOfMessages = 2;
    private final boolean exitOnEmptyQueue = true;


    @Before
    public void setUp() throws IOException {
        sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, exitOnEmptyQueue);
    }

    /**
     * Test constructor without URL - throws exception
     */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithoutURL() {
        new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, null, taskProcessor, exitOnEmptyQueue);
    }

    /**
     * Test submitMessage - messages are empty and exitOnEmptyQueue = true
     */
    @Test
    public void testSubmitMessageWithEmptyListExitTrue() {
        List<Message> messages = new ArrayList<>();
        sqsListener.submitMessage(messages);
        new Verifications() {
            {
                sqsListener.shutdown();
                times = 1;
            }
        };
    }

    /**
     * Test submitMessage - messages are empty and exitOnEmptyQueue = false
     */
    @Test
    public void testSubmitMessageWithEmptyListExitFalse() {
        List<Message> messages = new ArrayList<>();
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, false);
        sqsListener.submitMessage(messages);
        new Verifications() {
            {
                sqsListener.shutdown();
                times = 0;
            }
        };
    }

    /**
     * Test submitMessage - messages are valid
     */
    @Test
    public void testSubmitMessage() {
        List<Message> messages = new ArrayList<>();
        messages.add(new Message());
        sqsListener.submitMessage(messages);
        new Verifications() {{
            taskProcessor.accept(messages); times = 1;
            sqs.deleteMessage(queueUrl, anyString); times = 1;
        }};
    }

    /**
     * Test pollAndExecute - SQS Client throws an Exception
     */
    @Test(expected = Exception.class)
    public void testPollAndExecuteWithException(@Mocked ReceiveMessageRequest receiveMessageRequest) throws Exception {
        new Expectations() {{ // an "expectation block"
            sqs.receiveMessage(receiveMessageRequest); result = new Exception("Faked error");
        }};
        sqsListener.pollAndExecute(receiveMessageRequest);
    }

    /**
     * Test pollAndExecute - SQS Client return messages
     */
    @Test
    public void testPollAndExecute(@Mocked ReceiveMessageRequest receiveMessageRequest,
                                   @Mocked ReceiveMessageResult receiveMessageResult) throws Exception {
        List<Message> messages = new ArrayList<>();
        messages.add(new Message());

        new Expectations() {{
            sqs.receiveMessage(receiveMessageRequest); result = receiveMessageResult;
            receiveMessageResult.getMessages(); result = messages;
        }};
        sqsListener.pollAndExecute(receiveMessageRequest);
        new Verifications() {{
            taskProcessor.accept(messages); times = 1;
            sqs.deleteMessage(queueUrl, anyString); times = 1;
        }};
    }


    /**
     * Test startup whn exitOnEmptyQueue = true
     */
    @Test
    public void testStartupTrueExitOnEmptyQueue(@Mocked ReceiveMessageRequest receiveMessageRequest,
                                                @Mocked ReceiveMessageResult receiveMessageResult) throws InterruptedException{
        sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, true);
        List<Message> messages = new ArrayList<>();
        messages.add(new Message());

        new Expectations() {{
            sqs.receiveMessage((ReceiveMessageRequest) any);
            result = receiveMessageResult;
            receiveMessageResult.getMessages();
            returns(messages, new ArrayList<>());
        }};
        sqsListener.startup();

        new Verifications() {{
            sqs.receiveMessage((ReceiveMessageRequest) any);
            times = 2;
            sqs.receiveMessage((ReceiveMessageRequest) any);
            sqs.deleteMessage(anyString, anyString);
            times = 1;
        }};
    }
}