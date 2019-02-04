package com.inttra.mercury.cam.bookingnotice.commands;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsAttacher;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingState;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeFinder;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.bookingnotice.service.BookingProcessingService;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.service.WithEventualConsistencyRetry;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static java.util.Collections.singletonList;

@Slf4j
@Singleton
public class BookingNoticeStateProcessor {
    private final BookingProcessingService bookingProcessingService;
    private final BookingNoticeFinder bookingNoticeFinder;
    private final BookingNoticeService bookingNoticeService;
    private final BookingEventsAttacher bookingEventsAttacher;
    private final ViewRecovery viewRecovery;
    private WithEventualConsistencyRetry<List<BookingEvent>> withEventualConsistencyRetry = new WithEventualConsistencyRetry<>();

    @Inject
    public BookingNoticeStateProcessor(BookingProcessingService bookingProcessingService,
                                       BookingNoticeFinder bookingNoticeFinder, BookingNoticeService bookingNoticeService,
                                       BookingEventsAttacher bookingEventsAttacher, ViewRecovery viewRecovery) {
        this.bookingProcessingService = bookingProcessingService;
        this.bookingNoticeFinder = bookingNoticeFinder;
        this.bookingNoticeService = bookingNoticeService;
        this.bookingEventsAttacher = bookingEventsAttacher;
        this.viewRecovery = viewRecovery;
    }

    public List<BookingEvent> handle(BookingCommand.ProcessState command) {
        final TenantContext tenantContext = command.getTenantContext();
        return withEventualConsistencyRetry.doWithRetry(() -> {
            Optional<BookingNotice> byId = bookingNoticeService.findById(tenantContext, command.getBookingNoticeId());
            if (byId.isPresent()) {
                Optional<BookingEvent> stateChangeEvent = createStateChangeEvent(tenantContext, byId.get());
                if (stateChangeEvent.isPresent()) {
                    return singletonList(stateChangeEvent.get());
                }
                return Collections.emptyList();
            }
            throw new StaleDataException("Booking notice has not been loaded eventually.");
        });
    }

    private Optional<BookingEvent> createStateChangeEvent(TenantContext tenantContext, BookingNotice bookingNotice) {
        if (BookingState.isRequest(bookingNotice) && BookingState.isExternalSource(bookingNotice)) {
            return processRequest(tenantContext, bookingNotice);
        } else if (BookingState.isTerminatingState(bookingNotice) || BookingState.isConfirm(bookingNotice)) {
            final Optional<BookingNotice> relatedBookingNoticeRequest =
                    bookingNoticeFinder.findRelatedBookingNoticeRequest(tenantContext, bookingNotice);
            if (relatedBookingNoticeRequest.isPresent()) {
                return processRequest(tenantContext, relatedBookingNoticeRequest.get());
            }
        }
        return Optional.empty();
    }

    private Optional<BookingEvent> processRequest(TenantContext tenantContext, BookingNotice bookingNoticeRequest) {
        final List<BookingNotice> relatedBookingNotices =
                bookingNoticeFinder.findRelatedBookingNotices(tenantContext, bookingNoticeRequest);
        Optional<BookingEvent> bookingProjection = bookingProcessingService.process(tenantContext, bookingNoticeRequest, relatedBookingNotices);
        bookingProjection.ifPresent(bookingEvent -> {
            viewRecovery.recover(singletonList(bookingEvent), () -> new SetIsExceptionView(bookingNoticeRequest));
            bookingEventsAttacher.attach(bookingNoticeRequest, singletonList(bookingEvent));
        });
        return bookingProjection;
    }
}
