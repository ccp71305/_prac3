package com.inttra.mercury.cam.bookingnotice.service;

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
    private final BookingProcessingRule bookingProcessingRule;

    @Inject
    public BookingProcessingService(TerminatingStateBookingProcessingRule terminatingStateContainerResolver,
                                    INTTRAConfirmBookingProcessingRule inttraConfirmContainerResolver,
                                    ExternalConfirmAmendBookingProcessingRule externalConfirmAmendContainerResolver,
                                    ExternalConfirmRequestBookingProcessingRule externalConfirmRequestContainerResolver) {
        terminatingStateContainerResolver.setNextRule(inttraConfirmContainerResolver);
        inttraConfirmContainerResolver.setNextRule(externalConfirmAmendContainerResolver);
        externalConfirmAmendContainerResolver.setNextRule(externalConfirmRequestContainerResolver);

        this.bookingProcessingRule = terminatingStateContainerResolver;
    }

    public Optional<BookingEvent> getBookingProjection(TenantContext tenantContext, BookingNotice request, List<BookingNotice> requestRelatedNotices) {
        requestRelatedNotices.sort(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));
        return bookingProcessingRule.applyToRequest(tenantContext, request, requestRelatedNotices);
    }
}
