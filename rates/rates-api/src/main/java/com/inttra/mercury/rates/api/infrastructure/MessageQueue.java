package com.inttra.mercury.rates.api.infrastructure;

import com.amazonaws.services.sqs.model.Message;

import java.util.List;

public interface MessageQueue {
    void put(Message message);

    List<Message> poll() throws InterruptedException;

    void ack(String receiptHandle);
}
