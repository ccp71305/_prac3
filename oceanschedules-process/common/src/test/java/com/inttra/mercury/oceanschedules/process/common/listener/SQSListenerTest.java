package com.inttra.mercury.oceanschedules.process.common.listener;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SQSListenerTest {
    @Mock
    private SQSClient sqs;

    @Mock
    private AmazonSQS amazonSQS;

    @Mock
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
        SQSListener spyListener = spy(sqsListener);
        spyListener.submitMessage(messages);
        verify(spyListener, times(1)).shutdown();
    }

    /**
     * Test submitMessage - messages are empty and exitOnEmptyQueue = false
     */
    @Test
    public void testSubmitMessageWithEmptyListExitFalse() {
        List<Message> messages = new ArrayList<>();
        SQSListener sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, false);
        SQSListener spyListener = spy(sqsListener);
        spyListener.submitMessage(messages);
        verify(spyListener, never()).shutdown();
    }

    /**
     * Test submitMessage - messages are valid
     */
    @Test
    public void testSubmitMessage() {
        List<Message> messages = new ArrayList<>();
        Message message = new Message();
        message.setReceiptHandle("test-receipt-handle");
        messages.add(message);
        sqsListener.submitMessage(messages);
        verify(taskProcessor, times(1)).accept(messages);
        verify(sqs, times(1)).deleteMessage(anyString(), anyString());
    }

    /**
     * Test pollAndExecute - SQS Client throws an Exception
     */
    @Test(expected = Exception.class)
    public void testPollAndExecuteWithException() throws Exception {
        ReceiveMessageRequest receiveMessageRequest = mock(ReceiveMessageRequest.class);
        when(sqs.receiveMessage(receiveMessageRequest)).thenThrow(new Exception("Faked error"));
        sqsListener.pollAndExecute(receiveMessageRequest);
    }

    /**
     * Test pollAndExecute - SQS Client return messages
     */
    @Test
    public void testPollAndExecute() throws Exception {
        ReceiveMessageRequest receiveMessageRequest = mock(ReceiveMessageRequest.class);
        ReceiveMessageResult receiveMessageResult = mock(ReceiveMessageResult.class);
        List<Message> messages = new ArrayList<>();
        Message message = new Message();
        message.setReceiptHandle("test-receipt-handle");
        messages.add(message);

        when(sqs.receiveMessage(receiveMessageRequest)).thenReturn(receiveMessageResult);
        when(receiveMessageResult.getMessages()).thenReturn(messages);
        sqsListener.pollAndExecute(receiveMessageRequest);
        verify(taskProcessor, times(1)).accept(messages);
        verify(sqs, times(1)).deleteMessage(anyString(), anyString());
    }


    /**
     * Test startup whn exitOnEmptyQueue = true
     */
    @Test
    public void testStartupTrueExitOnEmptyQueue() throws InterruptedException{
        sqsListener = new SQSListener(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, true);
        ReceiveMessageResult receiveMessageResult = mock(ReceiveMessageResult.class);
        List<Message> messages = new ArrayList<>();
        Message message = new Message();
        message.setReceiptHandle("test-receipt-handle");
        messages.add(message);

        when(sqs.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(receiveMessageResult);
        when(receiveMessageResult.getMessages()).thenReturn(messages, new ArrayList<>());
        sqsListener.startup();

        verify(sqs, times(2)).receiveMessage(any(ReceiveMessageRequest.class));
        verify(sqs, times(1)).deleteMessage(anyString(), anyString());
    }
}