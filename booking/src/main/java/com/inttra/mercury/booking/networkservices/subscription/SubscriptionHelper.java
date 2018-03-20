package com.inttra.mercury.booking.networkservices.subscription;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.networkservices.subscription.model.ContextCode;

public class SubscriptionHelper {

    public  static ContextCode getContextCodeFromBookingState(BookingState bookingState) throws  Exception{
        switch (bookingState){
            case REQUEST:
                return ContextCode.BK_REQUEST;

            case AMEND:
                return ContextCode.BK_AMEND;

            case CANCEL:
                return ContextCode.BK_CANCEL;

            case CONFIRM:
                return ContextCode.BK_AMEND;

            case PENDING:
            case REPLACE:
                return ContextCode.BK_AMEND;

            case DECLINE:
                return ContextCode.BK_AMEND;

            default:
                throw new Exception("Invalid Booking State");

        }
    }

}
