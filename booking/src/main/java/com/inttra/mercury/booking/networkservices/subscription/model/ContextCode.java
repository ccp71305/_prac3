package com.inttra.mercury.booking.networkservices.subscription.model;

import com.inttra.mercury.booking.model.BookingState;
import java.util.Arrays;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum ContextCode {
    BK_REQUEST,
    BK_AMEND,
    BK_CONFIRM,
    BK_CANCEL,
    BK_DECLINE,
    BK_PENDING;
}

