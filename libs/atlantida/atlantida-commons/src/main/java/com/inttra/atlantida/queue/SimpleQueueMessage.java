package com.inttra.atlantida.queue;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SimpleQueueMessage implements QueueMessage {
    private String body;
    private String receiptHandle;
}
