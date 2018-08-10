package com.inttra.mercury.rates.infrastructure;

import com.amazonaws.services.sqs.model.Message;

import java.util.List;

public interface MessagesHandler {
    void onMessagesPolled(MessageQueue sourceQueue, List<Message> messages);
}
