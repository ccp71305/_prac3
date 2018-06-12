package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.model.BookingCommand;
import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.bookingnotice.service.BookingEventsAttacher;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public abstract class AbstractBookingCommandHandler<T extends BookingCommand> {
    private final BookingNoticeService bookingNoticeService;
    private final ViewRecovery viewRecovery;
    private final BookingEventsAttacher bookingEventsAttacher;

    protected AbstractBookingCommandHandler(BookingNoticeService bookingNoticeService, ViewRecovery viewRecovery, BookingEventsAttacher bookingEventsAttacher) {
        this.bookingNoticeService = bookingNoticeService;
        this.viewRecovery = viewRecovery;
        this.bookingEventsAttacher = bookingEventsAttacher;
    }

    public List<BookingEvent> handle(T command) {
        Optional<BookingNotice> optionalBookingNotice = bookingNoticeService.findById(command.getTenantContext(), command.getBookingNoticeId());
        if (optionalBookingNotice.isPresent()) {
            BookingNotice bookingNotice = optionalBookingNotice.get();
            BookingNoticeView bookingNoticeView = viewRecovery.recover(bookingNotice);
            List<BookingEvent> bookingEvents = handle(bookingNoticeView, command);
            bookingEventsAttacher.attach(bookingNotice, bookingEvents);
            return bookingEvents;
        }
        return Collections.emptyList();
    }

    protected abstract List<BookingEvent> handle(BookingNoticeView bookingNoticeView, T command);
}
