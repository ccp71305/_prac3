package com.inttra.mercury.cam.bookingnotice.mappers;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;

@Singleton
public class AllocationMatchedToConfirmedMapper {
    private final Clock clock;

    @Inject
    public AllocationMatchedToConfirmedMapper(Clock clock) {
        this.clock = clock;
    }

    public BookingEvent.AllocationMatchConfirmed confirm(BookingEvent.AllocationMatched allocationMatched, String confirmationSourceId, int bookedTeuQuantity) {
        return BookingEvent.AllocationMatchConfirmed.builder()
                .tenantContext(allocationMatched.getTenantContext())
                .uniqueMatchId(allocationMatched.getUniqueMatchId())
                .parentBookingRequestId(allocationMatched.getParentBookingRequestId())
                .freightForwarderReference(allocationMatched.getFreightForwarderReference())
                .uniqueMatchId(allocationMatched.getUniqueMatchId())
                .forecastId(allocationMatched.getForecastId())
                .contractId(allocationMatched.getContractId())
                .supplyId(allocationMatched.getSupplyId())
                .allocationId(allocationMatched.getAllocationId())
                .bookedTeuQuantity(bookedTeuQuantity)
                .sourceBookingNoticeId(confirmationSourceId)
                .created(LocalDateTime.now(clock))
                .build();
    }
}
