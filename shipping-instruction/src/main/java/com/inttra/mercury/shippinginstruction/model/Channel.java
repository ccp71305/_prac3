package com.inttra.mercury.shippinginstruction.model;

import lombok.Getter;

/**
 * The means by which a message/operation has been delivered to the
 * booking application.
 */
public enum Channel {
    WEB("Web"),
    API("API"),
    EDI("EDI"),
    DESKTOP("Desktop");

    @Getter
    private String description;

    Channel(String description) {
        this.description = description;
    }
}
