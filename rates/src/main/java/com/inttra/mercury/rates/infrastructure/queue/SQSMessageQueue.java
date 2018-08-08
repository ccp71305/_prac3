package com.inttra.mercury.rates.infrastructure.queue;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.DeleteMessageRequest;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.inttra.mercury.rates.infrastructure.MessageQueue;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class SQSMessageQueue implements MessageQueue {
    private final AmazonSQS amazonSQS;
    private final QueueConfig queueConfig;

    SQSMessageQueue(AmazonSQS amazonSQS, QueueConfig queueConfig) {
        this.amazonSQS = amazonSQS;
        this.queueConfig = queueConfig;
    }

    @Override
    public void put(Message message) {
        amazonSQS.sendMessage(new SendMessageRequest()
                .withQueueUrl(queueConfig.getQueueUrl())
                .withMessageBody(message.getBody()));
    }

    @Override
    public List<Message> poll() throws InterruptedException {
        ReceiveMessageResult receiveMessageResult = amazonSQS.receiveMessage(new ReceiveMessageRequest()
                .withQueueUrl(queueConfig.getQueueUrl())
                .withMaxNumberOfMessages(queueConfig.getMaxMessages())
                .withWaitTimeSeconds(queueConfig.getWaitTime())
                .withVisibilityTimeout(queueConfig.getReadVisibilityTimeout()));
        return receiveMessageResult.getMessages();
    }

    @Override
    public void ack(String receiptHandle) {
        amazonSQS.deleteMessage(new DeleteMessageRequest()
                .withQueueUrl(queueConfig.getQueueUrl())
                .withReceiptHandle(receiptHandle));
    }
}
