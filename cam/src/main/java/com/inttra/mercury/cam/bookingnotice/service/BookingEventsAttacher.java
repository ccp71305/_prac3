package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingEventHandler;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
public class BookingEventsAttacher {
    private final BookingNoticeDao bookingNoticeDao;

    @Inject
    public BookingEventsAttacher(BookingNoticeDao bookingNoticeDao) {
        this.bookingNoticeDao = bookingNoticeDao;
    }

    public void attach(BookingEventHandler handler, String bookingNoticeId, List<? extends BookingEvent> events) {
        if (!events.isEmpty()) {
            Optional<BookingNotice> bookingNoticeOptional = bookingNoticeDao.findOne(bookingNoticeId);
            if (bookingNoticeOptional.isPresent()) {
                BookingNotice bookingNotice = bookingNoticeOptional.get();
                attachPersisting(events, bookingNotice);
                events.forEach(event -> event.visit(handler));
            } else {
                throw new RuntimeException("AllocationBooking notice event cannot be attached.");
            }
        }
    }

    private void attachPersisting(List<? extends BookingEvent> events, BookingNotice bookingNotice) {
        List<BookingEvent> bookingEvents = bookingNotice.getBookingEvents();
        if (bookingEvents == null) {
            bookingEvents = new ArrayList<>();
            bookingNotice.setBookingEvents(bookingEvents);
        }
        for (BookingEvent event : events) {
            if (isAttachable(bookingNotice, event)) {
                bookingEvents.add(event);
            } else {
                throw new RuntimeException("AllocationBooking notice event cannot be attached.");
            }
        }
        bookingNoticeDao.save(bookingNotice);
    }

    private boolean isAttachable(BookingNotice bookingNotice, BookingEvent event) {
        return event.getGlobalParticipantId() == bookingNotice.getGlobalParticipantId()
                || event.getGlobalParticipantId() == TenantContextFactory.SYSTEM_TENANT_ID;
    }
}
