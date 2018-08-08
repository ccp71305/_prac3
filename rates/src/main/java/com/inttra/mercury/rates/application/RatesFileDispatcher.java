package com.inttra.mercury.rates.application;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.FileStorage;
import com.inttra.mercury.rates.infrastructure.MessagesHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class RatesFileDispatcher implements MessagesHandler {
    private final FileStorage fileStorage;

    @Inject
    public RatesFileDispatcher(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    @Override
    public void onMessagesPolled(List<Message> messages) {
        log.info("Received messages for file processing: " + messages.size());
    }
}
