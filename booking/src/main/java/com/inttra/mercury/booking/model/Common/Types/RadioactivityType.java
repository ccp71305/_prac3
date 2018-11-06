package com.inttra.mercury.booking.model.Common.Types;

import lombok.Getter;

public enum RadioactivityType {
    MBQ("Megabecquerels");

    @Getter
    private String description;

    RadioactivityType(String description) {
        this.description = description;
    }
}
