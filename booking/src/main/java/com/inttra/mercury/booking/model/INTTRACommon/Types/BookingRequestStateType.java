package com.inttra.mercury.booking.model.INTTRACommon.Types;

import com.inttra.mercury.booking.model.BookingState;

public enum BookingRequestStateType {
    BookingRequest(BookingState.REQUEST),
    BookingAmendment(BookingState.AMEND),
    BookingCancelled(BookingState.CANCEL);

    private BookingState state;

    private BookingRequestStateType(BookingState state) {
        this.state = state;
    }

    public BookingState getValue() {
        return this.state;
    }

    public String toString() {
        return state.toString();
    }
}
