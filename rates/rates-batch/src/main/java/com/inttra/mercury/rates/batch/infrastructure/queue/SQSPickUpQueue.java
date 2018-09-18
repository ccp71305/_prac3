package com.inttra.mercury.rates.batch.infrastructure.queue;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.QueueDoesNotExistException;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.inttra.mercury.rates.batch.infrastructure.PickUpQueue;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class SQSPickUpQueue implements PickUpQueue {
    private final AmazonSQS amazonSQS;
    private final QueueConfig queueConfig;
    private final String queueUrl;

    SQSPickUpQueue(AmazonSQS amazonSQS, QueueConfig queueConfig) {
        this.amazonSQS = amazonSQS;
        this.queueConfig = queueConfig;
        queueUrl = getQueueUrl(amazonSQS, queueConfig.getQueueName());
    }

    @Override
    public List<Message> poll() throws InterruptedException {
        ReceiveMessageResult receiveMessageResult = amazonSQS.receiveMessage(new ReceiveMessageRequest()
                .withQueueUrl(queueUrl)
                .withMaxNumberOfMessages(queueConfig.getMaxMessages())
                .withWaitTimeSeconds(queueConfig.getWaitTimeSeconds())
                .withVisibilityTimeout(queueConfig.getVisibilityTimeoutSeconds()));
        return receiveMessageResult.getMessages();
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

    @Override
    public String toString() {
        return queueUrl;
    }
}
