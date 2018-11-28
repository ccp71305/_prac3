package com.inttra.atlantida.queue;

public interface QueueMessage {
    String getMessageId();

    String getBody();

    String getReceiptHandle();
}
