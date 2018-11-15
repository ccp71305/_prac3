package com.inttra.mercury.sqs;

import com.amazonaws.services.sqs.model.Message;

public interface DropOffQueue {
    void put(Message message);
}
