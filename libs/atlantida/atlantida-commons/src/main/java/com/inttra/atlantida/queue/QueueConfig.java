package com.inttra.atlantida.queue;

public interface QueueConfig {

    String getQueueName();

    String getDeadLetterQueueName();

    int getMaxMessagesPerPoll();

    int getVisibilityTimeoutSeconds();

    int getPollWaitTimeSeconds();
}
