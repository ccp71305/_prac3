package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsProcessor;
import com.inttra.mercury.cam.bookingnotice.events.ValidationView;
import com.inttra.mercury.cam.core.ExceptionLoggedRunnable;

import java.util.concurrent.Executor;

@Singleton
public class AcceptedBookingsSubmitter {
    private final Executor asyncExecutor;
    private final BookingEventsProcessor bookingEventsProcessor;

    @Inject
    public AcceptedBookingsSubmitter(Executor asyncExecutor, BookingEventsProcessor bookingEventsProcessor) {
        this.asyncExecutor = asyncExecutor;
        this.bookingEventsProcessor = bookingEventsProcessor;
    }

    void submitSync(ValidationView validationView) {
        handleEvents(validationView);
    }

    void submitAsync(ValidationView validationView) {
        asyncExecutor.execute(new ExceptionLoggedRunnable(() -> handleEvents(validationView)));
    }

    private void handleEvents(ValidationView validationView) {
        for (BookingEvent.RequestAccepted requestAccepted : validationView.getRequestsAccepted()) {
            requestAccepted.visit(bookingEventsProcessor);
        }
        for (BookingEvent.CancelAccepted cancelAccepted : validationView.getCancelsAccepted()) {
            cancelAccepted.visit(bookingEventsProcessor);
        }
        for (BookingEvent.ConfirmAccepted confirmAccepted : validationView.getConfirmsAccepted()) {
            confirmAccepted.visit(bookingEventsProcessor);
        }
    }
}
