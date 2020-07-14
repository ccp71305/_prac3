package com.inttra.mercury.reportbridge.booking;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.reportbridge.booking.model.MessageDetail;
import com.inttra.mercury.reportbridge.booking.services.BookingFeedService;
import com.inttra.mercury.reportbridge.common.FeedProcessorTask;
import com.inttra.mercury.reportbridge.common.sns.SNSNotification;
import com.inttra.mercury.util.JsonSupport;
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
    private final ExecutorService executorService;

    private BookingFeedService bookingFeedService;

    @Inject
    public BookingFeedProcessorTask(@Named(FEEDPROCESSOR_NAME) ExecutorService executorService,  BookingFeedService bookingFeedService) {
        this.executorService = executorService;
        this.bookingFeedService = bookingFeedService;
    }

    @Override
    public Future<?> process(List<Message> messages, Consumer<Message> successCallback) {
        return executorService.submit(() -> {execute(messages, successCallback);});
    }

    @Timed
    private void execute(List<Message> messages, Consumer<Message> successCallback) {
        log.debug("Processing Messages: ");
        if (messages != null && !messages.isEmpty()) {
            for (Message message : messages) {
                execute(message, successCallback);
            }
        }
    }

    @Timed
    private void execute(Message message, Consumer<Message> successCallback) {
        try {
            SNSNotification snsNotification = JsonSupport.fromJson(message.getBody(), SNSNotification.class);
            MessageDetail detail = JsonSupport.fromJson(snsNotification.getMessage(), MessageDetail.class);
            bookingFeedService.processMessage(detail);
            successCallback.accept(message);
        }
        catch (Exception e) {
            log.error(String.format("Error handling message %s with body %s: %s", message.getMessageId(), message.getBody(), e.toString()), e);
        }
    }
}
