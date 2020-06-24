package com.inttra.mercury.reportbridge.booking;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.reportbridge.common.FeedProcessorTask;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Named;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.function.Consumer;

@Singleton
@Slf4j
public class BookingFeedProcessorTask implements FeedProcessorTask {

    public static final String FEEDPROCESSOR_NAME = "Booking";
    final ExecutorService executorService;


    @Inject
    public BookingFeedProcessorTask(@Named("processor") ExecutorService executorService) {
        this.executorService = executorService;
    }

    @Override
    public Future<?> process(List<Message> messages, Consumer<Message> successCallback) {
        return executorService.submit(() -> {execute(messages, successCallback);});
    }

    @Timed
    public void execute(List<Message> messages, Consumer<Message> successCallback) {
        log.debug("Processing Messages: ");
        if (messages != null && !messages.isEmpty()) {
            for (Message message : messages) {
                try {
                    execute(message, successCallback);
                }
                catch (Exception e) {
                    log.error(String.format("Error handling message %s with receipt handle %s: %s", message.getMessageId(), message.getReceiptHandle(), e.toString()), e);
                }
            }
        }
    }

    @Timed
    private boolean execute(Message message, Consumer<Message> successCallback) {
        return false;
    }

    @Override
    public String getName() {
        return FEEDPROCESSOR_NAME;
    }
}
