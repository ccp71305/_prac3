package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum BookingResponseType {
    Accepted("Confirmed - Accepted"),
    ConditionallyAccepted("Confirmed - Conditional Accepted"),
    Pending("Pending");

    @Getter
    private String description;
}
