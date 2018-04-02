package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.bookingnotice.service.rules.BookingProjectionRule;
import com.inttra.mercury.cam.bookingnotice.service.rules.ExternalConfirmAmendBookingProjectionRule;
import com.inttra.mercury.cam.bookingnotice.service.rules.ExternalConfirmRequestBookingProjectionRule;
import com.inttra.mercury.cam.bookingnotice.service.rules.INTTRAConfirmBookingProjectionRule;
import com.inttra.mercury.cam.bookingnotice.service.rules.TerminatingStateBookingProjectionRule;

import java.util.List;
import java.util.Optional;

public class BookingAllocationService {

    private List<BookingProjectionRule> bookingProjectionRules;

    @Inject
    public BookingAllocationService(TerminatingStateBookingProjectionRule terminatingStateContainerResolver,
                                    INTTRAConfirmBookingProjectionRule inttraConfirmContainerResolver,
                                    ExternalConfirmAmendBookingProjectionRule externalConfirmAmendContainerResolver,
                                    ExternalConfirmRequestBookingProjectionRule externalConfirmRequestContainerResolver) {
        bookingProjectionRules = ImmutableList.of(terminatingStateContainerResolver,
                inttraConfirmContainerResolver,
                externalConfirmAmendContainerResolver,
                externalConfirmRequestContainerResolver);
    }

    public Optional<BookingProjection> getBookingProjection(List<BookingNotice> bookingNotices) {
        return bookingProjectionRules.stream()
                .map(rule -> rule.getBookingProjection(bookingNotices))
                .filter(Optional::isPresent)
                .findFirst()
                .orElse(Optional.empty());
    }
}
