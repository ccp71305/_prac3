package com.inttra.mercury.booking.model.Common.Types;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum DateType {

    EARLIEST_DEPARTURE_DATE,
    LATEST_DELIVERY_DATE,
    BL_RELEASE_DATE;

    @JsonCreator
    public static DateType fromValue(String text) {
        for (DateType v : DateType.values()) {
            if (String.valueOf(v.name()).equals(text)) {
                return v;
            }
        }
        return null;
    }
}
