package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.rules.BookingProcessingRule;
import com.inttra.mercury.cam.bookingnotice.service.rules.ExternalConfirmAmendBookingProcessingRule;
import com.inttra.mercury.cam.bookingnotice.service.rules.ExternalConfirmRequestBookingProcessingRule;
import com.inttra.mercury.cam.bookingnotice.service.rules.INTTRAConfirmBookingProcessingRule;
import com.inttra.mercury.cam.bookingnotice.service.rules.TerminatingStateBookingProcessingRule;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import javax.inject.Singleton;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Singleton
public class BookingProcessingService {
    private final List<BookingProcessingRule> bookingProcessingRules;

    @Inject
    public BookingProcessingService(TerminatingStateBookingProcessingRule terminatingStateContainerResolver,
                                    INTTRAConfirmBookingProcessingRule inttraConfirmContainerResolver,
                                    ExternalConfirmAmendBookingProcessingRule externalConfirmAmendContainerResolver,
                                    ExternalConfirmRequestBookingProcessingRule externalConfirmRequestContainerResolver) {
        bookingProcessingRules = ImmutableList.of(terminatingStateContainerResolver,
                inttraConfirmContainerResolver,
                externalConfirmAmendContainerResolver,
                externalConfirmRequestContainerResolver);
    }

    public Optional<BookingEvent> getBookingProjection(TenantContext tenantContext, BookingNotice request, List<BookingNotice> requestRelatedNotices) {
        requestRelatedNotices.sort(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));
        for (BookingProcessingRule rule : bookingProcessingRules) {
            Optional<BookingEvent> event = rule.applyToRequest(tenantContext, request, requestRelatedNotices);
            if (event.isPresent()) {
                return event;
            }
        }
        return Optional.empty();
    }
}
