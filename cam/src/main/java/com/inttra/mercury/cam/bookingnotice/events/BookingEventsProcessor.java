package com.inttra.mercury.cam.bookingnotice.events;

import com.inttra.mercury.cam.bookingnotice.commands.AllocationMatchCommandHandler;
import com.inttra.mercury.cam.bookingnotice.commands.AmendConfirmCommandHandler;
import com.inttra.mercury.cam.bookingnotice.commands.BookingCommand;
import com.inttra.mercury.cam.bookingnotice.commands.BookingNoticeStateProcessor;
import com.inttra.mercury.cam.bookingnotice.commands.BookingTerminationCommandHandler;
import com.inttra.mercury.cam.bookingnotice.commands.ExternalConfirmCommandHandler;
import com.inttra.mercury.cam.bookingnotice.commands.SupplyMatchCommandHandler;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
public class BookingEventsProcessor implements BookingEventHandler {
    private final BookingTerminationCommandHandler bookingTerminationCommandHandler;
    private final ExternalConfirmCommandHandler externalConfirmCommandHandler;
    private final BookingEventHandler[] bookingEventHandlers;
    private final AmendConfirmCommandHandler amendConfirmCommandHandler;
    private final AllocationMatchCommandHandler allocationMatchCommandHandler;
    private final SupplyMatchCommandHandler supplyMatchCommandHandler;
    private final BookingNoticeStateProcessor bookingNoticeStateProcessor;

    @Inject
    BookingEventsProcessor(
            BookingTerminationCommandHandler bookingTerminationCommandHandler,
            ExternalConfirmCommandHandler externalConfirmCommandHandler,
            SupplyMatchEventHandler supplyMatchEventHandler,
            AllocationMatchEventHandler allocationMatchEventHandler,
            AmendConfirmCommandHandler amendConfirmCommandHandler, AllocationMatchCommandHandler allocationMatchCommandHandler, SupplyMatchCommandHandler supplyMatchCommandHandler, BookingNoticeStateProcessor bookingNoticeStateProcessor) {
        this.bookingTerminationCommandHandler = bookingTerminationCommandHandler;
        this.externalConfirmCommandHandler = externalConfirmCommandHandler;
        this.amendConfirmCommandHandler = amendConfirmCommandHandler;
        this.allocationMatchCommandHandler = allocationMatchCommandHandler;
        this.supplyMatchCommandHandler = supplyMatchCommandHandler;
        this.bookingNoticeStateProcessor = bookingNoticeStateProcessor;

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
    public void onRequestAccepted(BookingEvent.RequestAccepted requestAccepted) {
        BookingCommand.MatchAllocations matchAllocations = BookingCommand.MatchAllocations.builder()
                .tenantContext(requestAccepted.getTenantContext())
                .bookingNoticeId(requestAccepted.getParentBookingRequestId())
                .build();
        List<BookingEvent> bookingEvents = allocationMatchCommandHandler.handle(matchAllocations);
        bookingEvents.forEach(event -> event.visit(this));

        BookingCommand.ProcessState command = BookingCommand.ProcessState.builder()
                .tenantContext(requestAccepted.getTenantContext())
                .bookingNoticeId(requestAccepted.getParentBookingRequestId())
                .build();
        List<BookingEvent> stateEvents = bookingNoticeStateProcessor.handle(command);
        stateEvents.forEach(event -> event.visit(this));
    }

    @Override
    public void onTerminated(BookingEvent.Terminated terminated) {
        BookingCommand.ReleaseAllMatches releaseAllMatches = BookingCommand.ReleaseAllMatches.builder()
                .tenantContext(terminated.getTenantContext())
                .bookingNoticeId(terminated.getParentBookingRequestId())
                .bookingTerminationId(terminated.getSourceBookingNoticeId())
                .build();
        List<BookingEvent> bookingEvents = bookingTerminationCommandHandler.handle(releaseAllMatches);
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
        List<BookingEvent> bookingEvents = amendConfirmCommandHandler.handle(command);
        bookingEvents.forEach(event -> event.visit(this));
    }

    @Override
    public void onExternallyConfirmed(BookingEvent.ExternallyConfirmed confirmed) {
        BookingCommand.ConfirmAllMatches command = BookingCommand.ConfirmAllMatches.builder()
                .tenantContext(confirmed.getTenantContext())
                .bookingNoticeId(confirmed.getParentBookingRequestId())
                .bookingConfirmationId(confirmed.getSourceBookingNoticeId())
                .build();
        List<BookingEvent> bookingEvents = externalConfirmCommandHandler.handle(command);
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
        List<BookingEvent> bookingEvents = amendConfirmCommandHandler.handle(command);
        bookingEvents.forEach(event -> event.visit(this));
    }

    @Override
    public void onNoAllocationMatched(BookingEvent.NoAllocationsMatched noAllocationsMatched) {
        BookingCommand.MatchSupply command = BookingCommand.MatchSupply.builder()
                .tenantContext(noAllocationsMatched.getTenantContext())
                .bookingNoticeId(noAllocationsMatched.getParentBookingRequestId())
                .build();
        List<BookingEvent> bookingEvents = supplyMatchCommandHandler.handle(command);
        bookingEvents.forEach(event -> event.visit(this));
    }

    @Override
    public void onConfirmAccepted(BookingEvent.ConfirmAccepted confirmAccepted) {
        BookingCommand.ProcessState command = BookingCommand.ProcessState.builder()
                .tenantContext(confirmAccepted.getTenantContext())
                .bookingNoticeId(confirmAccepted.getSourceBookingNoticeId())
                .build();
        List<BookingEvent> stateEvents = bookingNoticeStateProcessor.handle(command);
        stateEvents.forEach(event -> event.visit(this));
    }

    @Override
    public void onCancelAccepted(BookingEvent.CancelAccepted cancelAccepted) {
        BookingCommand.ProcessState command = BookingCommand.ProcessState.builder()
                .tenantContext(cancelAccepted.getTenantContext())
                .bookingNoticeId(cancelAccepted.getSourceBookingNoticeId())
                .build();
        List<BookingEvent> stateEvents = bookingNoticeStateProcessor.handle(command);
        stateEvents.forEach(event -> event.visit(this));
    }
}
