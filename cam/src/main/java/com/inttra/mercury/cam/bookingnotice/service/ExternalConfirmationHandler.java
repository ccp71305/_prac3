package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Singleton
public class ExternalConfirmationHandler {
    private final Clock clock;

    @Inject
    public ExternalConfirmationHandler(Clock clock) {
        this.clock = clock;
    }

    public List<BookingEvent> getMatchConfirms(BookingNotice.RecoveredState recoveredState, BookingEvent.ExternallyConfirmed confirmed) {
        List<BookingEvent.AllocationMatched> allocationMatches = recoveredState.getAllocationMatches();
        if (!allocationMatches.isEmpty()) {
            return allocationMatches.stream()
                    .map(allocationMatched -> BookingEvent.AllocationMatchConfirmed.builder()
                            .tenantContext(allocationMatched.getTenantContext())
                            .uniqueMatchId(allocationMatched.getUniqueMatchId())
                            .freightForwarderReference(allocationMatched.getFreightForwarderReference())
                            .allocationId(allocationMatched.getAllocationId())
                            .supplyId(allocationMatched.getSupplyId())
                            .forecastId(allocationMatched.getForecastId())
                            .contractId(allocationMatched.getContractId())
                            .bookedTeuQuantity(allocationMatched.getBookedTeuQuantity())
                            .parentBookingRequestId(allocationMatched.getParentBookingRequestId())
                            .sourceBookingNoticeId(confirmed.getSourceBookingNoticeId())
                            .created(LocalDateTime.now(clock))
                            .build())
                    .collect(toList());
        } else {
            List<BookingEvent.SupplyMatched> supplyMatches = recoveredState.getSupplyMatches();
            return supplyMatches.stream().map(supplyMatched -> BookingEvent.SupplyMatchConfirmed.builder()
                    .created(LocalDateTime.now(clock))
                    .tenantContext(supplyMatched.getTenantContext())
                    .parentBookingRequestId(supplyMatched.getParentBookingRequestId())
                    .freightForwarderReference(supplyMatched.getFreightForwarderReference())
                    .supplyId(supplyMatched.getSupplyId())
                    .contractId(supplyMatched.getContractId())
                    .bookedTeuQuantity(supplyMatched.getBookedTeuQuantity())
                    .sourceBookingNoticeId(confirmed.getSourceBookingNoticeId())
                    .build())
                    .collect(toList());
        }
    }
}
