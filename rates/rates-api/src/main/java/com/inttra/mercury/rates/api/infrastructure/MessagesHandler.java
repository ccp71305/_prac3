package com.inttra.mercury.rates.api.infrastructure;

import com.amazonaws.services.sqs.model.Message;

import java.util.List;

public interface MessagesHandler {
    void onMessagesPolled(MessageQueue sourceQueue, List<Message> messages);
}
