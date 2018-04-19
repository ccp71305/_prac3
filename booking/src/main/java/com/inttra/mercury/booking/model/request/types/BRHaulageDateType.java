package com.inttra.mercury.booking.model.request.types;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum BRHaulageDateType {
    RequestedDoorDeliveryDate,
    EmptyPositioningDate,
    FullPickUpDateTime,
    RequestedPositionDateAtStopOff,
    RequestedEmptyPickUpDate;

    @JsonCreator
    public static BRHaulageDateType fromValue(String text) {
        for (BRHaulageDateType v : BRHaulageDateType.values()) {
            if (String.valueOf(v.name()).equals(text)) {
                return v;
            }
        }
        return null;
    }
}
