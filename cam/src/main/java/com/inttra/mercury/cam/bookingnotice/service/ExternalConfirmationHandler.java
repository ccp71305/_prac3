package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.AllocationMatchedToConfirmedMapper;
import com.inttra.mercury.cam.bookingnotice.SupplyMatchedToConfirmedMapper;
import com.inttra.mercury.cam.bookingnotice.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.model.BookingCommand;
import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Singleton
public class ExternalConfirmationHandler extends AbstractBookingCommandHandler<BookingCommand.ConfirmAllMatches> {
    private final AllocationMatchedToConfirmedMapper matchedToConfirmedMapper;
    private final SupplyMatchedToConfirmedMapper supplyMatchedToConfirmedMapper;

    @Inject
    public ExternalConfirmationHandler(BookingNoticeService bookingNoticeService, ViewRecovery viewRecovery, BookingEventsAttacher bookingEventsAttacher, AllocationMatchedToConfirmedMapper matchedToConfirmedMapper, SupplyMatchedToConfirmedMapper supplyMatchedToConfirmedMapper) {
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
