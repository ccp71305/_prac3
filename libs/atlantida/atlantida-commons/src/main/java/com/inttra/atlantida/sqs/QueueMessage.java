package com.inttra.atlantida.sqs;

public interface QueueMessage {
    String getMessageId();

    String getBody();

    String getReceiptHandle();
}
