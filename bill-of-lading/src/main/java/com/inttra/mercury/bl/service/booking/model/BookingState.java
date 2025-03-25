package com.inttra.mercury.bl.service.booking.model;

import lombok.Getter;

public enum BookingState {
    REQUEST(false),
    PENDING(true),
    CONFIRM(true),
    AMEND(false),
    DECLINE(true),
    CANCEL(false),
    REPLACE(true);

    @Getter
    private boolean isCarrierStatus;

    private BookingState(boolean isCarrierStatus) {
        this.isCarrierStatus = isCarrierStatus;
    }

}
