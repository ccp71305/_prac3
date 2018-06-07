package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.redshift.model.BookingState;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
public class BookingEventsAttacher {
    private final BookingNoticeDao bookingNoticeDao;
    private final BookingRequestPostProcessor bookingRequestPostProcessor;

    @Inject
    public BookingEventsAttacher(BookingNoticeDao bookingNoticeDao, BookingRequestPostProcessor bookingRequestPostProcessor) {
        this.bookingNoticeDao = bookingNoticeDao;
        this.bookingRequestPostProcessor = bookingRequestPostProcessor;
    }

    public void attach(TenantContext tenantContext, String bookingNoticeId, List<? extends BookingEvent> events) {
        Optional<BookingNotice> bookingNoticeOptional = bookingNoticeDao.findOne(bookingNoticeId)
                .filter(tenantContext)
                .filter(BookingState::isRequest);
        if (bookingNoticeOptional.isPresent()) {
            BookingNotice bookingNotice = bookingNoticeOptional.get();
            List<BookingEvent> bookingEvents = bookingNotice.getBookingEvents();
            if (bookingEvents == null) {
                bookingEvents = new ArrayList<>();
            }
            bookingEvents.addAll(events);
            bookingNoticeDao.save(bookingNotice);
            events.forEach(event-> event.visit(bookingRequestPostProcessor));
        }
        throw new RuntimeException("Booking notice cannot be attached.");
    }
}
