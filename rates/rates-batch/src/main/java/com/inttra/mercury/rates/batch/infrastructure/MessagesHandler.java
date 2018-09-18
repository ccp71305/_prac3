package com.inttra.mercury.rates.batch.infrastructure;

import com.amazonaws.services.sqs.model.Message;

import java.util.List;

public interface MessagesHandler {
    void onMessagesPolled(PickUpQueue sourceQueue, List<Message> messages);
}
