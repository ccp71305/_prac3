package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import java.util.List;
import java.util.Optional;

abstract class AbstractBookingProcessingRule implements BookingProcessingRule {
    private BookingProcessingRule nextRule;

    @Override
    public void setNextRule(BookingProcessingRule nextRule) {
        this.nextRule = nextRule;
    }

    Optional<BookingEvent> visitNextRuleIfPresent(TenantContext tenantContext,
                                                  BookingNotice request,
                                                  List<BookingNotice> bookingNotices) {
        return nextRule == null ? Optional.empty() : nextRule.applyToRequest(tenantContext, request, bookingNotices);
    }
}
