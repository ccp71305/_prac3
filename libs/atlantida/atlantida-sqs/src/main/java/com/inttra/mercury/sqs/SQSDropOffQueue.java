package com.inttra.mercury.sqs;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.QueueDoesNotExistException;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.inttra.atlantida.sqs.DropOffQueue;
import com.inttra.atlantida.sqs.QueueMessage;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SQSDropOffQueue implements DropOffQueue {
    private final AmazonSQS amazonSQS;
    private final String queueUrl;

    public SQSDropOffQueue(AmazonSQS amazonSQS, String dropOffQueueName) {
        this.amazonSQS = amazonSQS;
        queueUrl = getQueueUrl(amazonSQS, dropOffQueueName);
    }

    @Override
    public void put(QueueMessage message) {
        amazonSQS.sendMessage(new SendMessageRequest()
                .withQueueUrl(queueUrl)
                .withMessageBody(message.getBody()));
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
