package com.inttra.mercury.booking.networkservices.subscription;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.ContextCode;

public class SubscriptionHelper {

    public static ContextCode getContextCodeFromBookingState(BookingState bookingState)
        throws Exception {
        switch (bookingState) {
            case REQUEST:
                return ContextCode.BK_REQUEST;
            case AMEND:
                return ContextCode.BK_AMEND;
            case CANCEL:
                return ContextCode.BK_CANCEL;
            case CONFIRM:
                return ContextCode.BK_CONFIRM;
            case PENDING:
            case REPLACE:
                return ContextCode.BK_PENDING;
            case DECLINE:
                return ContextCode.BK_DECLINE;
            default:
                throw new Exception("Invalid Booking State");
        }
    }

    public static String getFormatFromActionType(ActionType actionType) {
        switch (actionType) {
            case EDI:
                return "IntegrationProfileFormat";
            case EMAIL:
                return ""; // Todo: to be changed.
            default:
                throw new IllegalArgumentException("Invalid ActionType");
        }
    }
}
