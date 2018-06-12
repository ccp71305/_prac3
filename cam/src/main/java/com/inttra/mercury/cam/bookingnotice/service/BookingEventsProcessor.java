package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingCommand;
import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingEventHandler;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
public class BookingEventsProcessor implements BookingEventHandler {
    private final BookingTerminationHandler bookingTerminationHandler;
    private final ExternalConfirmationHandler externalConfirmationHandler;
    private final BookingEventHandler[] bookingEventHandlers;
    private final AmendConfirmHandler amendConfirmHandler;

    @Inject
    BookingEventsProcessor(
            BookingTerminationHandler bookingTerminationHandler,
            ExternalConfirmationHandler externalConfirmationHandler,
            SupplyMatchEventHandler supplyMatchEventHandler,
            AllocationMatchEventHandler allocationMatchEventHandler,
            AmendConfirmHandler amendConfirmHandler) {
        this.bookingTerminationHandler = bookingTerminationHandler;
        this.externalConfirmationHandler = externalConfirmationHandler;
        this.amendConfirmHandler = amendConfirmHandler;

        bookingEventHandlers = new BookingEventHandler[]{supplyMatchEventHandler, allocationMatchEventHandler};
    }

    @Override
    public void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
        for (BookingEventHandler handler : bookingEventHandlers) {
            handler.onAllocationMatched(allocationMatched);
        }
    }

    @Override
    public void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched) {
        for (BookingEventHandler handler : bookingEventHandlers) {
            handler.onSupplyMatched(supplyMatched);
        }
    }

    @Override
    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        for (BookingEventHandler handler : bookingEventHandlers) {
            handler.onAllocationMatchConfirmed(allocationMatchConfirmed);
        }
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
        for (BookingEventHandler handler : bookingEventHandlers) {
            handler.onAllocationMatchReleased(allocationMatchReleased);
        }
    }

    @Override
    public void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
        for (BookingEventHandler handler : bookingEventHandlers) {
            handler.onSupplyMatchConfirmed(supplyMatchConfirmed);
        }
    }

    @Override
    public void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
        for (BookingEventHandler handler : bookingEventHandlers) {
            handler.onSupplyMatchReleased(supplyMatchReleased);
        }
    }

    @Override
    public void onTerminated(BookingEvent.Terminated terminated) {
        BookingCommand.ReleaseAllMatches releaseAllMatches = BookingCommand.ReleaseAllMatches.builder()
                .tenantContext(terminated.getTenantContext())
                .bookingNoticeId(terminated.getParentBookingRequestId())
                .bookingTerminationId(terminated.getSourceBookingNoticeId())
                .build();
        List<BookingEvent> bookingEvents = bookingTerminationHandler.handle(releaseAllMatches);
        bookingEvents.forEach(event -> event.visit(this));
    }

    @Override
    public void onInttraConfirmed(BookingEvent.InttraConfirmed inttraConfirmed) {
        BookingCommand.ConfirmOneReleaseRestMatches command = BookingCommand.ConfirmOneReleaseRestMatches.builder()
                .tenantContext(inttraConfirmed.getTenantContext())
                .bookingNoticeId(inttraConfirmed.getParentBookingRequestId())
                .bookingAmendId(inttraConfirmed.getSourceBookingNoticeId())
                .bookingConfirmationId(inttraConfirmed.getSourceBookingNoticeId())
                .bookedTeuQuantity(inttraConfirmed.getBookedTeuQuantity())
                .build();
        List<BookingEvent> bookingEvents = amendConfirmHandler.handle(command);
        bookingEvents.forEach(event -> event.visit(this));
    }

    @Override
    public void onExternallyConfirmed(BookingEvent.ExternallyConfirmed confirmed) {
        BookingCommand.ConfirmAllMatches command = BookingCommand.ConfirmAllMatches.builder()
                .tenantContext(confirmed.getTenantContext())
                .bookingNoticeId(confirmed.getParentBookingRequestId())
                .bookingConfirmationId(confirmed.getSourceBookingNoticeId())
                .build();
        List<BookingEvent> bookingEvents = externalConfirmationHandler.handle(command);
        bookingEvents.forEach(event -> event.visit(this));
    }

    @Override
    public void onAmendConfirmed(BookingEvent.AmendConfirmed amendConfirmed) {
        BookingCommand.ConfirmOneReleaseRestMatches command = BookingCommand.ConfirmOneReleaseRestMatches.builder()
                .tenantContext(amendConfirmed.getTenantContext())
                .bookingNoticeId(amendConfirmed.getParentBookingRequestId())
                .bookingAmendId(amendConfirmed.getSourceBookingNoticeId())
                .bookingConfirmationId(amendConfirmed.getSourceBookingNoticeId())
                .bookedTeuQuantity(amendConfirmed.getBookedTeuQuantity())
                .build();
        List<BookingEvent> bookingEvents = amendConfirmHandler.handle(command);
        bookingEvents.forEach(event -> event.visit(this));
    }
}
