package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;

import java.util.List;
import java.util.Optional;

public class BookingAllocationService {

    private List<BookingAllocationRule> bookingAllocationRules;

    @Inject
    public BookingAllocationService(TerminatingStateBookingAllocationRule terminatingStateContainerResolver,
                                    INTTRAConfirmBookingAllocationRule inttraConfirmContainerResolver,
                                    ExternalConfirmAmendBookingAllocationRule externalConfirmAmendContainerResolver,
                                    ExternalConfirmRequestBookingAllocationRule externalConfirmRequestContainerResolver) {
        bookingAllocationRules = ImmutableList.of(terminatingStateContainerResolver,
                inttraConfirmContainerResolver,
                externalConfirmAmendContainerResolver,
                externalConfirmRequestContainerResolver);
    }

    public Optional<BookingAllocation> getBookingAllocation(List<BookingNotice> bookingNotices) {
        return bookingAllocationRules.stream()
                .map(x -> x.getBookingAllocation(bookingNotices))
                .filter(Optional::isPresent)
                .findFirst()
                .orElse(Optional.empty());
    }
}
