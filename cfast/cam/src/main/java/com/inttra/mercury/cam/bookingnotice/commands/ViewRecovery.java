package com.inttra.mercury.cam.bookingnotice.commands;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsRetriever;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.function.Supplier;

@Singleton
public class ViewRecovery {
    private final BookingEventsRetriever bookingEventsRetriever;

    @Inject
    public ViewRecovery(BookingEventsRetriever bookingEventsRetriever) {
        this.bookingEventsRetriever = bookingEventsRetriever;
    }

    public <R extends BookingEventHandler> R recover(List<BookingEvent> bookingEvents, Supplier<R> viewInstanceProvider) {
        R recoveredState = viewInstanceProvider.get();
        if (bookingEvents != null) {
            for (BookingEvent event : bookingEvents) {
                event.visit(recoveredState);
            }
        }
        return recoveredState;
    }

    public <R extends BookingEventHandler> R recover(BookingNotice bookingNotice, Supplier<R> viewInstanceProvider) {
        return recover(bookingEventsRetriever.retrieve(bookingNotice), viewInstanceProvider);
    }
}
