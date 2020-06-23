package com.inttra.mercury.reportbridge.booking;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Singleton;
import com.inttra.mercury.reportbridge.common.FeedProcessorTask;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.Future;
import java.util.function.Consumer;

@Singleton
@Slf4j
public class BookingFeedProcessorTask implements FeedProcessorTask {

    @Override
    public Future<?> process(List<Message> messages, Consumer<Message> successCallback) {
        return null;
    }
}
