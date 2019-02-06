package com.inttra.mercury.cam.bookingnotice.model;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.tenant.TenantContext;

@Singleton
public final class ExceptionIndexKeyFactory {
    private static final String SEPERATOR = "|";

    private static final String EXCEPTION_MARKER = "EXCEPTION";
    private static final String NO_EXCEPTION_MARKER = "NOEXCEPTION";

    private static final String DISMISSED_MARKER = "DISMISSED";
    private static final String NOT_DISMISSED_MARKER = "NOTDISMISSED";

    public String createHashKeyFromBookingNotice(BookingNotice bookingNotice) {
        return String.join(SEPERATOR,
                Integer.toString(bookingNotice.getGlobalParticipantId()),
                bookingNotice.isException() && BookingState.isRequest(bookingNotice) ? EXCEPTION_MARKER : NO_EXCEPTION_MARKER,
                bookingNotice.isDismissed() ? DISMISSED_MARKER : NOT_DISMISSED_MARKER);
    }

    public String createHashKeyForNonDismissedExceptions(TenantContext tenantContext) {
        return String.join(SEPERATOR,
                Integer.toString(tenantContext.getGlobalParticipantId()),
                EXCEPTION_MARKER,
                NOT_DISMISSED_MARKER);
    }
}
