package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
public class BookingEventsAttacher {
    private final BookingNoticeService bookingNoticeService;

    @Inject
    public BookingEventsAttacher(BookingNoticeService bookingNoticeService) {
        this.bookingNoticeService = bookingNoticeService;
    }

    public void attach(BookingNotice bookingNotice, List<? extends BookingEvent> events) {
        List<BookingEvent> bookingEvents = bookingNotice.getBookingEvents();
        if (bookingEvents == null) {
            bookingEvents = new ArrayList<>();
            bookingNotice.setBookingEvents(bookingEvents);
        }
        for (BookingEvent event : events) {
            if (isAttachable(bookingNotice, event)) {
                bookingEvents.add(event);
            } else {
                throw new RuntimeException("Booking notice event cannot be attached.");
            }
        }
        Optional<? extends BookingEvent> first = events.stream().findFirst();
        if (first.isPresent()) {
            TenantContext context = first.get().getTenantContext();
            bookingNoticeService.save(context, bookingNotice);
        }
    }

    private boolean isAttachable(BookingNotice bookingNotice, BookingEvent event) {
        return event.getTenantContext().test(bookingNotice);
    }
}
