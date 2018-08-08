package com.inttra.mercury.rates.application;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.infrastructure.MessageQueue;
import com.inttra.mercury.rates.infrastructure.MessagesHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class RatesDynamoWriter implements MessagesHandler {
    @Override
    public void onMessagesPolled(MessageQueue queue, List<Message> messages) {
        log.info("Saving to dynamo: " + messages.size());
    }
}
