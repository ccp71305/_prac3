package com.inttra.mercury.cam.bookingnotice.commands;

import com.inttra.mercury.cam.bookingnotice.commands.AbstractBookingCommandHandler;
import com.inttra.mercury.cam.bookingnotice.commands.BookingCommand;
import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsAttacher;
import com.inttra.mercury.cam.bookingnotice.mappers.AllocationMatchedToConfirmedMapper;
import com.inttra.mercury.cam.bookingnotice.mappers.SupplyMatchedToConfirmedMapper;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Singleton
public class ExternalConfirmCommandHandler extends AbstractBookingCommandHandler<BookingCommand.ConfirmAllMatches> {
    private final AllocationMatchedToConfirmedMapper matchedToConfirmedMapper;
    private final SupplyMatchedToConfirmedMapper supplyMatchedToConfirmedMapper;

    @Inject
    public ExternalConfirmCommandHandler(BookingNoticeService bookingNoticeService, ViewRecovery viewRecovery, BookingEventsAttacher bookingEventsAttacher, AllocationMatchedToConfirmedMapper matchedToConfirmedMapper, SupplyMatchedToConfirmedMapper supplyMatchedToConfirmedMapper) {
        super(bookingNoticeService, viewRecovery, bookingEventsAttacher);
        this.matchedToConfirmedMapper = matchedToConfirmedMapper;
        this.supplyMatchedToConfirmedMapper = supplyMatchedToConfirmedMapper;
    }

    @Override
    protected List<BookingEvent> handle(BookingNoticeView bookingNoticeView, BookingCommand.ConfirmAllMatches command) {
        List<BookingEvent.AllocationMatched> allocationMatches = bookingNoticeView.getAllocationMatches();
        List<BookingEvent.SupplyMatched> supplyMatches = bookingNoticeView.getSupplyMatches();
        return Stream.concat(
                allocationMatches.stream()
                        .map(allocationMatched -> matchedToConfirmedMapper.confirm(allocationMatched,
                                command.getBookingConfirmationId(), allocationMatched.getBookedTeuQuantity())),
                supplyMatches.stream()
                        .map(supplyMatched -> supplyMatchedToConfirmedMapper.confirm(supplyMatched,
                                command.getBookingConfirmationId(), supplyMatched.getBookedTeuQuantity()))
        ).collect(Collectors.toList());
    }
}
