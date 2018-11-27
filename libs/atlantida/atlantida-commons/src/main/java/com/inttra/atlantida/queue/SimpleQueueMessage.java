package com.inttra.atlantida.queue;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SimpleQueueMessage implements QueueMessage {
    private String messageId;
    private String body;
    private String receiptHandle;
}
