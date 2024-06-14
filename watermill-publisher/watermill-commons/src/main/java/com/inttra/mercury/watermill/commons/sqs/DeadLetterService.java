package com.inttra.mercury.watermill.commons.sqs;

import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.util.List;

@Slf4j
public class DeadLetterService implements Runnable {
    private final SQSListenerClient sqsListener;
    private final SQSClient sqsSender;
    private final String sourceQueue;
    private final String targetQueue;

    @Inject
    public DeadLetterService(final SQSListenerClient sqsListener, final SQSClient sqsSender,
                             final String sourceQueue, final String targetQueue) {
        this.sqsListener = sqsListener;
        this.sqsSender = sqsSender;
        this.sourceQueue = sourceQueue;
        this.targetQueue = targetQueue;
    }

    @Override
    public void run() {
        int retry = 0;
        log.info("Executing DeadLetterService...");
        try {
            while (retry < 3) {
                ReceiveMessageRequest receiveMessageRequest = new ReceiveMessageRequest(sourceQueue);
                receiveMessageRequest.setWaitTimeSeconds(20);
                receiveMessageRequest.setMaxNumberOfMessages(10);
                List<Message> messages = sqsListener.receiveMessage(receiveMessageRequest).getMessages();
                if (messages != null && messages.size() > 0) {
                    for (Message message : messages) {
                        log.info("Moving SQS Message to DLQ -" + message.getMessageId());
                        sqsSender.sendMessage(targetQueue, message.getBody());
                        sqsSender.deleteMessage(sourceQueue, message.getReceiptHandle());
                    }
                } else {
                    ++retry;
                }
            }
        } catch (Exception ex) {
            log.error("Error in DeadLetterService :"  + ex.getMessage(), ex);
        }
    }
}
