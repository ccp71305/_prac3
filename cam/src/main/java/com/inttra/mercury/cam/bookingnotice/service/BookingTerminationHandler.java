package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.AllocationMatchedToReleasedMapper;
import com.inttra.mercury.cam.bookingnotice.SupplyMatchedToReleasedMapper;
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
public class BookingTerminationHandler extends AbstractBookingCommandHandler<BookingCommand.ReleaseAllMatches> {
    private AllocationMatchedToReleasedMapper allocationMatchedToReleasedMapper;
    private SupplyMatchedToReleasedMapper supplyMatchedToReleasedMapper;

    @Inject
    public BookingTerminationHandler(BookingNoticeService bookingNoticeService, ViewRecovery viewRecovery, BookingEventsAttacher bookingEventsAttacher, AllocationMatchedToReleasedMapper allocationMatchedToReleasedMapper, SupplyMatchedToReleasedMapper supplyMatchedToReleasedMapper) {
        super(bookingNoticeService, viewRecovery, bookingEventsAttacher);
        this.allocationMatchedToReleasedMapper = allocationMatchedToReleasedMapper;
        this.supplyMatchedToReleasedMapper = supplyMatchedToReleasedMapper;
    }

    @Override
    protected List<BookingEvent> handle(BookingNoticeView bookingNoticeView, BookingCommand.ReleaseAllMatches command) {
        List<BookingEvent.AllocationMatched> allocationMatches = bookingNoticeView.getAllocationMatches();
        List<BookingEvent.SupplyMatched> supplyMatches = bookingNoticeView.getSupplyMatches();

        return Stream.concat(
                allocationMatches.stream()
                        .map(allocationMatched -> allocationMatchedToReleasedMapper.release(allocationMatched,
                                command.getBookingTerminationId())),
                supplyMatches.stream()
                        .map(supplyMatched -> supplyMatchedToReleasedMapper.release(supplyMatched,
                                command.getBookingTerminationId()))
        ).collect(Collectors.toList());
    }
}
