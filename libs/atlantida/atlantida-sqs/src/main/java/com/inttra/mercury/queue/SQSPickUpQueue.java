package com.inttra.mercury.queue;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.QueueDoesNotExistException;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueConfig;
import com.inttra.atlantida.queue.QueueMessage;
import com.inttra.atlantida.queue.SimpleQueueMessage;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class SQSPickUpQueue implements PickUpQueue {
    private final AmazonSQS amazonSQS;
    private final QueueConfig queueConfig;
    private final String queueUrl;

    public SQSPickUpQueue(AmazonSQS amazonSQS, QueueConfig queueConfig) {
        this.amazonSQS = amazonSQS;
        this.queueConfig = queueConfig;
        queueUrl = getQueueUrl(amazonSQS, queueConfig.getQueueName());
    }

    @Override
    public List<QueueMessage> poll() throws Exception {
        ReceiveMessageResult receiveMessageResult = amazonSQS.receiveMessage(
                new ReceiveMessageRequest()
                        .withQueueUrl(queueUrl)
                        .withMaxNumberOfMessages(queueConfig.getMaxMessagesPerPoll())
                        .withWaitTimeSeconds(queueConfig.getPollWaitTimeSeconds())
                        .withVisibilityTimeout(queueConfig.getVisibilityTimeoutSeconds()));
        return receiveMessageResult.getMessages().stream()
                .map(SQSPickUpQueue::toMessage)
                .collect(Collectors.toList());
    }

    @Override
    public void ack(String receiptHandle) {
        amazonSQS.deleteMessage(new DeleteMessageRequest()
                .withQueueUrl(queueUrl)
                .withReceiptHandle(receiptHandle));
    }

    private String getQueueUrl(AmazonSQS amazonSQS, String queueName) {
        try {
            return amazonSQS.getQueueUrl(queueName)
                    .getQueueUrl();
        } catch (QueueDoesNotExistException e) {
            log.error("Queue does not exist: " + queueName, e);
            throw new RuntimeException(e);
        }
    }

    private static QueueMessage toMessage(Message message) {
        return SimpleQueueMessage.builder()
                .messageId(message.getMessageId())
                .receiptHandle(message.getReceiptHandle())
                .body(message.getBody())
                .build();
    }

    @Override
    public String toString() {
        return queueUrl;
    }
}
