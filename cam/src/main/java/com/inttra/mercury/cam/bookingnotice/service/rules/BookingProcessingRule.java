package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import java.util.List;
import java.util.Optional;

@FunctionalInterface
public interface BookingProcessingRule {
    Optional<BookingEvent> applyToRequest(TenantContext tenantContext, BookingNotice request, List<BookingNotice> bookingNotices);
}