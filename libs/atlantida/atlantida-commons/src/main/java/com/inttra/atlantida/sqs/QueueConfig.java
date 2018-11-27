package com.inttra.atlantida.sqs;

public interface QueueConfig {

    String getQueueName();

    String getDeadLetterQueueName();

    int getMaxMessagesPerPoll();

    int getVisibilityTimeoutSeconds();

    int getPollWaitTimeSeconds();
}
