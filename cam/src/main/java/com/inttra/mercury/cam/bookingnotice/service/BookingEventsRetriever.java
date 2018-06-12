package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;

import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;

import static com.google.common.base.MoreObjects.firstNonNull;

@Singleton
public class BookingEventsRetriever {
    public List<BookingEvent> retrieve(BookingNotice bookingNotice) {
        return firstNonNull(bookingNotice.getBookingEvents(), new ArrayList<>());
    }
}
