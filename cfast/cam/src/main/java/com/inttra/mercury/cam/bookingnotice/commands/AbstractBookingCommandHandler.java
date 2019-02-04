package com.inttra.mercury.cam.bookingnotice.commands;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsAttacher;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.service.WithEventualConsistencyRetry;

import java.util.List;
import java.util.Optional;

public abstract class AbstractBookingCommandHandler<T extends BookingCommand> implements BookingCommandHandler<T> {
    private final BookingNoticeService bookingNoticeService;
    private final ViewRecovery viewRecovery;
    private final BookingEventsAttacher bookingEventsAttacher;
    private final WithEventualConsistencyRetry<List<BookingEvent>> withEventualConsistencyRetry = new WithEventualConsistencyRetry<>();


    AbstractBookingCommandHandler(BookingNoticeService bookingNoticeService, ViewRecovery viewRecovery, BookingEventsAttacher bookingEventsAttacher) {
        this.bookingNoticeService = bookingNoticeService;
        this.viewRecovery = viewRecovery;
        this.bookingEventsAttacher = bookingEventsAttacher;
    }

    public List<BookingEvent> handle(T command) {
        return withEventualConsistencyRetry.doWithRetry(() -> {
            Optional<BookingNotice> optionalBookingNotice = bookingNoticeService.findById(command.getTenantContext(), command.getBookingNoticeId());
            if (optionalBookingNotice.isPresent()) {
                BookingNotice bookingNotice = optionalBookingNotice.get();
                BookingNoticeView bookingNoticeView = viewRecovery.recover(bookingNotice, BookingNoticeView::new);
                List<BookingEvent> bookingEvents = handleCommand(bookingNotice, bookingNoticeView, command);
                viewRecovery.recover(bookingEvents, () -> new SetIsExceptionView(bookingNotice));
                bookingEventsAttacher.attach(bookingNotice, bookingEvents);
                return bookingEvents;
            }
            throw new StaleDataException("Booking notice has not been loaded eventually.");
        });
    }

    protected abstract List<BookingEvent> handleCommand(BookingNotice bookingNotice, BookingNoticeView bookingNoticeView, T command);
}
