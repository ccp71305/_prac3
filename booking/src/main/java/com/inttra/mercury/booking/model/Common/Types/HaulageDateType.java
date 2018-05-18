package com.inttra.mercury.booking.model.Common.Types;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.inttra.mercury.booking.util.MessageSupport;
import java.util.Locale;

public enum HaulageDateType {
    RequestedDoorDeliveryDate,
    EmptyPositioningDate,
    FullPickUpDateTime,
    RequestedPositionDateAtStopOff,
    RequestedEmptyPickUpDate,
    EstimatedDoorDeliveryDate,
    EarliestDropOffDate,
    ClosingDate,
    EmptyPickupDate,
    StopOffPositioningDate;

    @JsonCreator
    public static HaulageDateType fromValue(String text) {
        for (HaulageDateType v : HaulageDateType.values()) {
            if (String.valueOf(v.name()).equals(text)) {
                return v;
            }
        }
        return null;
    }

    private static final MessageSupport descriptions = new MessageSupport("HaulageDateType");

    public String getDescription() {
        return getDescription(Locale.getDefault());
    }

    public String getDescription(Locale locale) {
        return descriptions.getString(toString(), locale);
    }
}
