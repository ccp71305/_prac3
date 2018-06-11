package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
public class BookingTerminationHandler {
    private final Clock clock;

    @Inject
    public BookingTerminationHandler(Clock clock) {
        this.clock = clock;
    }

    public List<BookingEvent> handle(BookingNotice.RecoveredState recoveredState, BookingEvent.Terminated terminated) {
        //release all matched
        List<BookingEvent.AllocationMatched> allocationMatches = recoveredState.getAllocationMatches();

        if (!allocationMatches.isEmpty()) {
            return allocationMatches.stream()
                    .map(allocationMatched -> BookingEvent.AllocationMatchReleased.builder()
                            .tenantContext(allocationMatched.getTenantContext())
                            .uniqueMatchId(allocationMatched.getUniqueMatchId())
                            .freightForwarderReference(allocationMatched.getFreightForwarderReference())
                            .allocationId(allocationMatched.getAllocationId())
                            .supplyId(allocationMatched.getSupplyId())
                            .forecastId(allocationMatched.getForecastId())
                            .contractId(allocationMatched.getContractId())
                            .parentBookingRequestId(allocationMatched.getParentBookingRequestId())
                            .sourceBookingNoticeId(terminated.getSourceBookingNoticeId())
                            .created(LocalDateTime.now(clock))
                            .build())
                    .collect(Collectors.toList());
        } else {
            List<BookingEvent.SupplyMatched> supplyMatches = recoveredState.getSupplyMatches();
            return supplyMatches.stream()
                    .map(supplyMatched -> BookingEvent.SupplyMatchReleased.builder()
                            .tenantContext(supplyMatched.getTenantContext())
                            .parentBookingRequestId(supplyMatched.getParentBookingRequestId())
                            .sourceBookingNoticeId(terminated.getSourceBookingNoticeId())
                            .supplyId(supplyMatched.getSupplyId())
                            .contractId(supplyMatched.getContractId())
                            .created(LocalDateTime.now(clock))
                            .build())
                    .collect(Collectors.toList());
        }
    }
}
