package com.inttra.mercury.booking.common.listener;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Listener Implementation - fetches AWS SQS messages.
 * Uses cloud-sdk-api QueueMessage abstraction for vendor-neutral messaging.
 * Migrated from AWS SDK 1.x to cloud-sdk-aws (AWS SDK 2.x wrapper).
 * AWS Recommends using Long Polling, also recommends polling for
 * messages in batches. The max is 10 messages in a poll.
 */
public class SQSListener implements Listener {
    private static final Logger LOGGER = LoggerFactory.getLogger(SQSListener.class);
    private final SQSClient sqs;
    private final int waitTimeSeconds;
    private final BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> taskProcessor;
    private final String queueUrl;
    private final int maxNumberOfMessages;
    private volatile boolean interrupted = false;

    /**
     * Constructs an SQS Listener
     *
     * @param sqs                 SQS client (cloud-sdk wrapper)
     * @param waitTimeSeconds     no of seconds to wait in polling
     *                            when 0-short polling, 1-20 long polling
     * @param maxNumberOfMessages maximum number of messages to return
     * @param queueUrl            SQS queue Url
     * @param taskProcessor       process the message
     * @throws IllegalArgumentException if the specified queueUrl is
     *                                  empty or null
     */
    public SQSListener(SQSClient sqs, int waitTimeSeconds, int maxNumberOfMessages,
                       String queueUrl, BiConsumer<List<QueueMessage<String>>, Consumer<QueueMessage<String>>> taskProcessor) {
        this.sqs = sqs;
        this.waitTimeSeconds = waitTimeSeconds;
        this.taskProcessor = taskProcessor;
        this.maxNumberOfMessages = maxNumberOfMessages;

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

    /**
     * List of messages will be a single message as per the Yaml
     * @param messages
     */
    private void submitMessage(List<QueueMessage<String>> messages) {
        if (!messages.isEmpty()) {
            taskProcessor.accept(messages, (message) -> {
                sqs.deleteMessage(this.queueUrl, message.getReceiptHandle());
            });
        }
    }

    void pollAndExecute() throws Exception {
        List<QueueMessage<String>> messages = sqs.receiveMessage(queueUrl, maxNumberOfMessages, waitTimeSeconds);
        submitMessage(messages);
    }

    /**
     * Starts the listener
     * The listeners run a loop polling for messages & submitting the received
     * messages to the dispatcher
     */
    @Override
    public void startup() {
        LOGGER.info("Listener " + getClass().getName() + " starting.");
        while (!isStop()) {
            try {
                while (!isStop()) {
                    pollAndExecute();
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                interrupted = true;
                LOGGER.error("Interrupt Exception in SQS Listener :", ex);
            } catch (Throwable ex) {
                LOGGER.error("Exception in SQS Listener :", ex);
            }
        }
        LOGGER.info("Listener " + getClass().getName() + " has been shut down.");
    }
}