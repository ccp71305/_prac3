package com.inttra.mercury.booking.networkservices.subscription.model;

import com.inttra.mercury.booking.model.BookingState;
import java.util.Arrays;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum ContextCode {
    BK_REQUEST(BookingState.REQUEST),
    BK_AMEND(BookingState.AMEND),
    BK_CONFIRM(BookingState.CONFIRM),
    BK_CANCEL(BookingState.CANCEL),
    BK_DECLINE(BookingState.DECLINE),
    BK_PENDING(BookingState.PENDING);

    @Getter
    private BookingState bookingState;


    public static ContextCode getContextCodeFromBookingState(BookingState bookingState){
        return Arrays.stream(ContextCode.values()).filter(contextCode -> contextCode.getBookingState().equals(bookingState)).findFirst().orElse(null);
    }

}

