package com.inttra.mercury.booking.bridge.common.messaging;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.cloudsdk.messaging.model.ReceiveMessageOptions;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * SQS Client wrapper for sending, receiving, and deleting messages from SQS queues.
 * Uses cloud-sdk-api MessagingClient abstraction for vendor-neutral messaging.
 * Migrated from AWS SDK 1.x to cloud-sdk-aws (AWS SDK 2.x wrapper).
 */
@Slf4j
@Singleton
public class SQSClient {
    private static final String FAILED_ATTEMPTS = "failedAttempts";
    private final MessagingClient<String> messagingClient;

    @Inject
    public SQSClient(MessagingClient<String> messagingClient) {
        this.messagingClient = messagingClient;
    }

    /**
     * Sends a message to the specified SQS queue.
     *
     * @param target  The queue URL
     * @param content The message content
     */
    public void sendMessage(String target, String content) {
        try {
            messagingClient.sendMessage(target, content);
            log.debug("SQS message sent successfully to queue: {}", target);
        } catch (Exception e) {
            log.error("Exception while sending to queue: {}", target, e);
            throw new RuntimeException(String.format("Sending failed to %s: %s", target, e.getMessage()), e);
        }
    }

    /**
     * Deletes a message from the specified SQS queue.
     *
     * @param queueUrl            The queue URL
     * @param messageReceiptHandle The message receipt handle
     */
    public void deleteMessage(String queueUrl, String messageReceiptHandle) {
        try {
            messagingClient.deleteMessage(queueUrl, messageReceiptHandle);
            log.debug("SQS message deleted successfully from queue: {}", queueUrl);
        } catch (Exception e) {
            log.error("Exception while deleting message from queue: {}", queueUrl, e);
            throw e;
        }
    }

    /**
     * Receives messages from the specified SQS queue.
     *
     * @param queueUrl        The queue URL
     * @param maxMessages     Maximum number of messages to receive
     * @param waitTimeSeconds Wait time for long polling
     * @return List of received messages
     */
    public List<QueueMessage<String>> receiveMessage(String queueUrl, int maxMessages, int waitTimeSeconds) {
        try {
            ReceiveMessageOptions options = ReceiveMessageOptions.builder()
                    .queueUrl(queueUrl)
                    .maxMessages(maxMessages)
                    .waitTimeSeconds(waitTimeSeconds)
                    .build();

            List<QueueMessage<String>> messages = messagingClient.receiveMessages(options);
            log.debug("Received {} messages from queue: {}", messages.size(), queueUrl);
            return messages;
        } catch (Exception e) {
            log.error("Exception while receiving messages from queue: {}", queueUrl, e);
            throw e;
        }
    }
}
