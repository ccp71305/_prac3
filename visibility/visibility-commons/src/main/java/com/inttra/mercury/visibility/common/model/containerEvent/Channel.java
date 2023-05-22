package com.inttra.mercury.visibility.common.model.containerEvent;

import lombok.Getter;

/**
 * The means by which a Container Event message has been delivered to the INTTRA Systems.
 */
public enum Channel {
    API("API"),
    EDI("EDI"),
    WATERMILL("WATRERMILL");

    @Getter
    private String description;

    Channel(String description) {
        this.description = description;
    }
}
