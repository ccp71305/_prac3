package com.inttra.atlantida.queue;

import com.google.common.util.concurrent.RateLimiter;
import com.inttra.atlantida.queue.PickUpQueue;
import com.inttra.atlantida.queue.QueueConfig;
import com.inttra.atlantida.queue.QueueMessage;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
class RateLimitingQueue implements PickUpQueue {
    private final PickUpQueue messageQueue;
    private final QueueConfig queueConfig;
    private final RateLimiter rateLimiter;

    public RateLimitingQueue(PickUpQueue messageQueue, QueueConfig queueConfig) {
        this.messageQueue = messageQueue;
        this.queueConfig = queueConfig;
        this.rateLimiter = RateLimiter.create(1.0 / queueConfig.getPollWaitTimeSeconds());
    }

    @Override
    public List<QueueMessage> poll() throws Exception {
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
