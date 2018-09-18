package com.inttra.mercury.rates.batch.infrastructure.queue;

import com.amazonaws.services.sqs.model.Message;
import com.google.common.util.concurrent.RateLimiter;
import com.inttra.mercury.rates.batch.infrastructure.PickUpQueue;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class RateLimitingQueue implements PickUpQueue {
    private final PickUpQueue messageQueue;
    private final QueueConfig queueConfig;
    private final RateLimiter rateLimiter;

    RateLimitingQueue(PickUpQueue messageQueue, QueueConfig queueConfig) {
        this.messageQueue = messageQueue;
        this.queueConfig = queueConfig;
        rateLimiter = RateLimiter.create(1.0 / queueConfig.getWaitTimeSeconds());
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
        return messageQueue.toString();
    }
}
