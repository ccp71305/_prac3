package com.inttra.mercury.cam.bookingnotice.commands;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsRetriever;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
public class ViewRecovery {
    private final BookingEventsRetriever bookingEventsRetriever;

    @Inject
    public ViewRecovery(BookingEventsRetriever bookingEventsRetriever) {
        this.bookingEventsRetriever = bookingEventsRetriever;
    }

    public BookingNoticeView recover(BookingNotice bookingNotice) {
        BookingNoticeView recoveredState = new BookingNoticeView();
        List<BookingEvent> bookingEvents = bookingEventsRetriever.retrieve(bookingNotice);
        if (bookingEvents != null) {
            for (BookingEvent event : bookingEvents) {
                event.visit(recoveredState);
            }
        }
        return recoveredState;
    }
}
