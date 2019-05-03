package com.inttra.mercury.common.listener.sqs;

import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.google.common.base.Strings;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.messaging.SQSListenerClient;
import com.inttra.mercury.common.threaddispatcher.Dispatcher;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Listener Implementation - fetches AWS SQS messages.
 * AWS Recommends using Long Polling, also recommends polling for
 * messages in batches. The max is 10 messages in a poll.
 */
@Slf4j
public class SQSListener implements Listener {
    private static final Logger logger = LoggerFactory.getLogger(SQSListener.class);
    private final SQSListenerClient sqs;
    private final int waitTimeSeconds;
    private final Dispatcher dispatcher;
    private final String queueUrl;
    private volatile boolean interrupted = false;

    /**
     * Constructs an SQS Listener
     *
     * @param sqs                 amazon SQS client
     * @param waitTimeSeconds     no of seconds to wait in polling
     *                            when 0-short polling, 1-20 long polling
     * @param maxNumberOfMessages maximum number of messages to return
     * @param queueUrl            SQS queue Url
     * @param dispatcher          process the message
     * @throws IllegalArgumentException if the specified queueUrl is
     *                                  empty or null
     */
    public SQSListener(SQSListenerClient sqs, int waitTimeSeconds, int maxNumberOfMessages,
                       String queueUrl, Dispatcher dispatcher) {
        this.sqs = sqs;
        this.waitTimeSeconds = waitTimeSeconds;
        this.dispatcher = dispatcher;

        if (Strings.isNullOrEmpty(queueUrl)) {
            throw new IllegalArgumentException("Queue URL cannot be null or empty.");
        } else {
            this.queueUrl = queueUrl;
        }
    }

    /**
     * Stops the listener
     * Interrupt to stop the listener thread which is running in a loop
     */
    @Override
    public void shutdown() {
        interrupted = true;
    }

    private boolean isStop() {
        return Thread.currentThread().isInterrupted() || interrupted;
    }

    private void submitMessage(List<Message> messages) {
        if (!messages.isEmpty()) {
            dispatcher.submit(messages, queueUrl);
        }
    }

    void pollAndExecute(ReceiveMessageRequest receiveMessageRequest) throws Exception {
        List<Message> messages = sqs.receiveMessage(receiveMessageRequest).getMessages();
        submitMessage(messages);
    }

    private ReceiveMessageRequest createRequestParams(int maxNoOfMessages) {
        ReceiveMessageRequest receiveMessageRequest = new ReceiveMessageRequest(queueUrl);
        receiveMessageRequest.setWaitTimeSeconds(waitTimeSeconds);
        receiveMessageRequest.setMaxNumberOfMessages(maxNoOfMessages);
        return receiveMessageRequest;
    }

    /**
     * Starts the listener
     * The listeners run a loop polling for messages & submitting the received
     * messages to the dispatcher
     */
    @Override
    public void startup() {
        logger.info("Listener " + getClass().getName() + " starting.");
        while (!isStop()) {
            try {
                while (!isStop()) {
                    int maxNoOfMessages = dispatcher.getIdleThreadCount();
                    if (maxNoOfMessages > 0) {
                        ReceiveMessageRequest receiveMessageRequest = createRequestParams(maxNoOfMessages);
                        pollAndExecute(receiveMessageRequest);
                    }
                }
            } catch (com.amazonaws.AbortedException | InterruptedException ex) {
                Thread.currentThread().interrupt();
                interrupted = true;
                logger.error("Abort Exception in SQS Listener :", ex);
            } catch (Throwable ex) {
                logger.error("Exception in SQS Listener :", ex);
            }
        }
        logger.info("Listener " + getClass().getName() + " has been shut down.");
    }

}