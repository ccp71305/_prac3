package com.inttra.mercury.booking.inbound.confirmation.types;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum BCHaulageDateType {
    EmptyPositioningDate,
    FullPickUpDateTime,
    EstimatedDoorDeliveryDate,
    EarliestDropOffDate,
    ClosingDate,
    EmptyPickupDate,
    RequestedDoorDeliveryDate,
    RequestedPositionDateAtStopOff,
    RequestedEmptyPickUpDate,
    StopOffPositioningDate;

    @JsonCreator
    public static BCHaulageDateType fromValue(String text) {
        for (BCHaulageDateType v : BCHaulageDateType.values()) {
            if (String.valueOf(v.name()).equals(text)) {
                return v;
            }
        }
        return null;
    }
}
