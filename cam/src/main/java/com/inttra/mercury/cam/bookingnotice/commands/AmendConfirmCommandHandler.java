package com.inttra.mercury.cam.bookingnotice.commands;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.bookingnotice.commands.AbstractBookingCommandHandler;
import com.inttra.mercury.cam.bookingnotice.commands.BookingCommand;
import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsAttacher;
import com.inttra.mercury.cam.bookingnotice.mappers.AllocationMatchedToConfirmedMapper;
import com.inttra.mercury.cam.bookingnotice.mappers.AllocationMatchedToReleasedMapper;
import com.inttra.mercury.cam.bookingnotice.mappers.SupplyMatchedToConfirmedMapper;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class AmendConfirmCommandHandler extends AbstractBookingCommandHandler<BookingCommand.ConfirmOneReleaseRestMatches> {
    private final AllocationMatchedToConfirmedMapper allocationMatchedToConfirmedMapper;
    private final AllocationMatchedToReleasedMapper allocationMatchedToReleasedMapper;
    private final SupplyMatchedToConfirmedMapper supplyMatchedToConfirmedMapper;

    @Inject
    public AmendConfirmCommandHandler(BookingNoticeService bookingNoticeService, ViewRecovery viewRecovery, BookingEventsAttacher bookingEventsAttacher, AllocationMatchedToConfirmedMapper allocationMatchedToConfirmedMapper, AllocationMatchedToReleasedMapper allocationMatchedToReleasedMapper, SupplyMatchedToConfirmedMapper supplyMatchedToConfirmedMapper) {
        super(bookingNoticeService, viewRecovery, bookingEventsAttacher);
        this.allocationMatchedToConfirmedMapper = allocationMatchedToConfirmedMapper;
        this.allocationMatchedToReleasedMapper = allocationMatchedToReleasedMapper;
        this.supplyMatchedToConfirmedMapper = supplyMatchedToConfirmedMapper;
    }

    @Override
    protected List<BookingEvent> handle(BookingNoticeView bookingNoticeView, BookingCommand.ConfirmOneReleaseRestMatches command) {
        List<BookingEvent.AllocationMatched> allocationMatches = bookingNoticeView.getAllocationMatches();
        Optional<BookingEvent.AllocationMatched> matchToConfirm = allocationMatches.stream()
                .max(Comparator.comparingInt(BookingEvent.AllocationMatched::getAllocationTeuQuantity));

        if (matchToConfirm.isPresent()) {
            BookingEvent.AllocationMatched allocationMatched = matchToConfirm.get();
            BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed = allocationMatchedToConfirmedMapper.confirm(allocationMatched,
                    command.getBookingConfirmationId(), command.getBookedTeuQuantity());
            List<BookingEvent.AllocationMatchReleased> allocationMatchReleases = allocationMatches.stream()
                    .filter(matched -> !matched.getUniqueMatchId().equals(allocationMatchConfirmed.getUniqueMatchId()))
                    .map(matched -> allocationMatchedToReleasedMapper.release(matched, command.getBookingAmendId()))
                    .collect(Collectors.toList());
            return ImmutableList.<BookingEvent>builder()
                    .add(allocationMatchConfirmed)
                    .addAll(allocationMatchReleases)
                    .build();
        }

        List<BookingEvent.SupplyMatched> supplyMatches = bookingNoticeView.getSupplyMatches();
        if (!supplyMatches.isEmpty()) {
            return supplyMatches.stream()
                    .map(supplyMatch -> supplyMatchedToConfirmedMapper.confirm(supplyMatch,
                            command.getBookingConfirmationId(), command.getBookedTeuQuantity()))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
