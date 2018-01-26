package com.inttra.mercury.booking.model.INTTRACommon.Types;

import com.inttra.mercury.booking.model.BookingState;

public enum BookingConfirmationStateType {
    BookingConfirm(BookingState.CONFIRM),
    BookingPending(BookingState.PENDING),
    BookingDecline(BookingState.DECLINE),
    BookingReplace(BookingState.REPLACE);

    private BookingState state;

    private BookingConfirmationStateType(BookingState state) {
        this.state = state;
    }

    public BookingState getValue() {
        return this.state;
    }
}
