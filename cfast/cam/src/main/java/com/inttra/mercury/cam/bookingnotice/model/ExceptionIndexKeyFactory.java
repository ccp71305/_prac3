package com.inttra.mercury.cam.bookingnotice.model;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.tenant.TenantContext;

@Singleton
public final class ExceptionIndexKeyFactory {
    private static final String SEPERATOR = "|";

    private static final String EXCEPTION_MARKER = "EXCEPTION";
    private static final String NO_EXCEPTION_MARKER = "NOEXCEPTION";

    private static final String DISCARDED_MARKER = "DISCARDED";
    private static final String NOT_DISCARDED_MARKER = "NOTDISCARDED";

    public String createHashKeyFromBookingNotice(BookingNotice bookingNotice) {
        return String.join(SEPERATOR,
                Integer.toString(bookingNotice.getGlobalParticipantId()),
                bookingNotice.isException() && BookingState.isRequest(bookingNotice) ? EXCEPTION_MARKER : NO_EXCEPTION_MARKER,
                bookingNotice.isDiscarded() ? DISCARDED_MARKER : NOT_DISCARDED_MARKER);
    }

    public String createHashKeyForNonDiscardedExceptions(TenantContext tenantContext) {
        return String.join(SEPERATOR,
                Integer.toString(tenantContext.getGlobalParticipantId()),
                EXCEPTION_MARKER,
                NOT_DISCARDED_MARKER);
    }
}
