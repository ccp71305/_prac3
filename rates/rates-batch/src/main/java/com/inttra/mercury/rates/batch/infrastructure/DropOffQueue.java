package com.inttra.mercury.rates.batch.infrastructure;

import com.amazonaws.services.sqs.model.Message;

public interface DropOffQueue {
    void put(Message message);
}
