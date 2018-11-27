package com.inttra.atlantida.queue;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SimpleQueueConfig implements QueueConfig {
    private String queueName;
    private String deadLetterQueueName;
    private int maxMessagesPerPoll;
    private int visibilityTimeoutSeconds;
    private int pollWaitTimeSeconds;
}
