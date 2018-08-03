package com.inttra.mercury.oceanschedules.process.common.listener;

import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import java.util.List;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Listener Implementation - fetches AWS SQS messages.
 * AWS Recommends using Long Polling, also recommends polling for
 * messages in batches. The max is 10 messages in a poll.
 *
 * Added an option to exit immediately when SQS is empty
 */
public class SQSListener implements Listener {

    private static final Logger logger = LoggerFactory.getLogger(SQSListener.class);
    private final SQSClient sqs;
    private final int waitTimeSeconds;
    private final Consumer<List<Message>> taskProcessor;
    private final String queueUrl;
    private final int maxNumberOfMessages;
    private final boolean exitOnEmptyQueue;
    private volatile boolean interrupted = false;
    private boolean processed = false;

    /**
     * Constructs an SQS Listener
     *
     * @param sqs amazon SQS client
     * @param waitTimeSeconds no of seconds to wait in polling
     * when 0-short polling, 1-20 long polling
     * @param maxNumberOfMessages maximum number of messages to return
     * @param queueUrl SQS queue Url
     * @param taskProcessor process the message
     * @throws IllegalArgumentException if the specified queueUrl is
     */
    public SQSListener(SQSClient sqs, int waitTimeSeconds, int maxNumberOfMessages,
            String queueUrl, Consumer<List<Message>> taskProcessor) {
        this(sqs, waitTimeSeconds, maxNumberOfMessages, queueUrl, taskProcessor, false);
    }

    /**
     * Constructs an SQS Listener
     *
     * @param sqs amazon SQS client
     * @param waitTimeSeconds no of seconds to wait in polling
     * when 0-short polling, 1-20 long polling
     * @param maxNumberOfMessages maximum number of messages to return
     * @param queueUrl SQS queue Url
     * @param taskProcessor process the message
     * @param exitOnEmptyQueue Exit when queue is empty (do not wait for new messages)
     * @throws IllegalArgumentException if the specified queueUrl is
     */
    public SQSListener(SQSClient sqs, int waitTimeSeconds, int maxNumberOfMessages,
                       String queueUrl, Consumer<List<Message>> taskProcessor, boolean exitOnEmptyQueue) {
        this.sqs = sqs;
        this.waitTimeSeconds = waitTimeSeconds;
        this.taskProcessor = taskProcessor;
        this.maxNumberOfMessages = maxNumberOfMessages;
        this.exitOnEmptyQueue = exitOnEmptyQueue;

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

    protected boolean isStop() {
        return Thread.currentThread().isInterrupted() || interrupted;
    }

    /**
     * List of messages will be a single message as per the Yaml
     * Processes the list of messages and then deletes it.
     * Assumes the taskProcessor will manage exception handling - Moving failed message to error queue
     *
     * @param messages - List of messages to be processed (assumed to be one)
     */
    protected void submitMessage(List<Message> messages) {
        if (!messages.isEmpty()) {
            taskProcessor.accept(messages);
            logger.debug("Deleting processed messages");
            // Always delete all messages in list
            for (Message message: messages) {
                logger.debug("Deleting message ID: {}", message.getMessageId());
                sqs.deleteMessage(queueUrl, message.getReceiptHandle());
            }
        } else if (exitOnEmptyQueue) {
            shutdown();
        }
    }

    protected void pollAndExecute(ReceiveMessageRequest receiveMessageRequest) throws Exception {
        List<Message> messages = sqs.receiveMessage(receiveMessageRequest).getMessages();
        submitMessage(messages);
    }

    protected ReceiveMessageRequest createRequestParams() {
        ReceiveMessageRequest receiveMessageRequest = new ReceiveMessageRequest(queueUrl);
        receiveMessageRequest.setWaitTimeSeconds(waitTimeSeconds);
        receiveMessageRequest.setMaxNumberOfMessages(maxNumberOfMessages);
        return receiveMessageRequest;
    }

    /**
     * Starts the listener
     * The listeners run a loop polling for messages & submitting the received
     * messages to the dispatcher
     * Will long poll forever, or if a limit is provided, up to the limit amount
     */
    @Override
    public void startup() {
        logger.info("Listener " + getClass().getName() + " starting.");
        ReceiveMessageRequest receiveMessageRequest = createRequestParams();
        while (!isStop()) {
            try {
                while (!isStop()) {
                    pollAndExecute(receiveMessageRequest);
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
