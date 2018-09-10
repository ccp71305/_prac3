package com.inttra.mercury.rates.batch.infrastructure.queue;

import com.amazonaws.services.sqs.model.Message;
import com.google.common.util.concurrent.RateLimiter;
import com.inttra.mercury.rates.batch.infrastructure.MessageQueue;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class RateLimitingQueue implements MessageQueue {
    private final MessageQueue messageQueue;
    private final QueueConfig queueConfig;
    private final RateLimiter rateLimiter;

    public RateLimitingQueue(MessageQueue messageQueue, QueueConfig queueConfig) {
        this.messageQueue = messageQueue;
        this.queueConfig = queueConfig;
        rateLimiter = RateLimiter.create(1.0 / queueConfig.getWaitTimeSeconds());
    }

    @Override
    public void put(Message message) {
        messageQueue.put(message);
    }

    @Override
    public List<Message> poll() throws InterruptedException {
        double waitTime = rateLimiter.acquire(1);
        if (waitTime > 0) {
            log.info("Polling queue {} wait time: {}", queueConfig.getQueueName(), waitTime);
        }
        return messageQueue.poll();
    }

    @Override
    public void ack(String receiptHandle) {
        messageQueue.ack(receiptHandle);
    }

    @Override
    public String toString() {
        return "RateLimitingQueue{" + messageQueue + '}';
    }
}
