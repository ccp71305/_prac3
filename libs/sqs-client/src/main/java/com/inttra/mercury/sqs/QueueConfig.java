package com.inttra.mercury.sqs;

import lombok.Getter;

import static com.google.common.base.Preconditions.checkArgument;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Getter
public final class QueueConfig {
    private final String queueName;
    private final String deadLetterQueueName;
    private final int maxMessagesPerPoll;
    private final int visibilityTimeoutSeconds;
    private final int waitTimeSeconds;

    public QueueConfig(
            String queueName,
            String deadLetterQueueName,
            int maxMessagesPerPoll,
            int visibilityTimeoutSeconds,
            int waitTimeSeconds) {
        checkArgument(isNotBlank(queueName), "queueName");
        checkArgument(isNotBlank(deadLetterQueueName), "deadLetterQueueName");
        checkArgument(maxMessagesPerPoll > 0, "maxMessagesPerPoll");
        checkArgument(visibilityTimeoutSeconds > 0, "visibilityTimeoutSeconds");
        checkArgument(waitTimeSeconds > 0, "waitTimeSeconds");

        this.queueName = queueName;
        this.deadLetterQueueName = deadLetterQueueName;
        this.maxMessagesPerPoll = maxMessagesPerPoll;
        this.visibilityTimeoutSeconds = visibilityTimeoutSeconds;
        this.waitTimeSeconds = waitTimeSeconds;
    }
}
