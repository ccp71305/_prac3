package com.inttra.mercury.cam.bookingnotice.mappers;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;

@Singleton
public class SupplyMatchedToConfirmedMapper {
    private final Clock clock;

    @Inject
    public SupplyMatchedToConfirmedMapper(Clock clock) {
        this.clock = clock;
    }

    public BookingEvent.SupplyMatchConfirmed confirm(BookingEvent.SupplyMatched supplyMatched, String confirmationSourceId, int bookedTeuQuantity) {
        return BookingEvent.SupplyMatchConfirmed.builder()
                .created(LocalDateTime.now(clock))
                .tenantContext(supplyMatched.getTenantContext())
                .parentBookingRequestId(supplyMatched.getParentBookingRequestId())
                .freightForwarderReference(supplyMatched.getFreightForwarderReference())
                .supplyId(supplyMatched.getSupplyId())
                .contractId(supplyMatched.getContractId())
                .bookedTeuQuantity(bookedTeuQuantity)
                .sourceBookingNoticeId(confirmationSourceId)
                .build();
    }
}
