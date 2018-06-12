package com.inttra.mercury.cam.bookingnotice.mappers;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;

@Singleton
public class SupplyMatchedToReleasedMapper {
    private final Clock clock;

    @Inject
    public SupplyMatchedToReleasedMapper(Clock clock) {
        this.clock = clock;
    }

    public BookingEvent.SupplyMatchReleased release(BookingEvent.SupplyMatched supplyMatched, String releaseSourceId) {
        return BookingEvent.SupplyMatchReleased.builder()
                .tenantContext(supplyMatched.getTenantContext())
                .parentBookingRequestId(supplyMatched.getParentBookingRequestId())
                .sourceBookingNoticeId(releaseSourceId)
                .supplyId(supplyMatched.getSupplyId())
                .contractId(supplyMatched.getContractId())
                .created(LocalDateTime.now(clock))
                .build();
    }
}
