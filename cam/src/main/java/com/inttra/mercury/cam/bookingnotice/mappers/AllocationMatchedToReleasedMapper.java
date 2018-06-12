package com.inttra.mercury.cam.bookingnotice.mappers;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;

@Singleton
public class AllocationMatchedToReleasedMapper {
    private final Clock clock;

    @Inject
    public AllocationMatchedToReleasedMapper(Clock clock) {
        this.clock = clock;
    }

    public BookingEvent.AllocationMatchReleased release(BookingEvent.AllocationMatched allocationMatched, String releaseSourceId) {
        return BookingEvent.AllocationMatchReleased.builder()
                .tenantContext(allocationMatched.getTenantContext())
                .uniqueMatchId(allocationMatched.getUniqueMatchId())
                .freightForwarderReference(allocationMatched.getFreightForwarderReference())
                .allocationId(allocationMatched.getAllocationId())
                .supplyId(allocationMatched.getSupplyId())
                .contractId(allocationMatched.getContractId())
                .forecastId(allocationMatched.getForecastId())
                .parentBookingRequestId(allocationMatched.getParentBookingRequestId())
                .sourceBookingNoticeId(releaseSourceId)
                .created(LocalDateTime.now(clock))
                .build();
    }
}
