package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import java.util.List;
import java.util.Optional;

public interface BookingProcessingRule {
    void setNextRule(BookingProcessingRule nextRule);

    Optional<BookingEvent> applyToRequest(TenantContext tenantContext,
                                          BookingNotice request,
                                          List<BookingNotice> bookingNotices);
}