package com.inttra.mercury.rates.batch.infrastructure;

import com.amazonaws.services.sqs.model.Message;

import java.util.List;

public interface PickUpQueue {
    List<Message> poll() throws InterruptedException;

    void ack(String receiptHandle);
}
