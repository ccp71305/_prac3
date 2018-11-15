package com.inttra.mercury.sqs;

import com.amazonaws.services.sqs.model.Message;

import java.util.List;

public interface MessagesHandler {
    void onMessagesPolled(PickUpQueue sourceQueue, List<Message> messages);
}
