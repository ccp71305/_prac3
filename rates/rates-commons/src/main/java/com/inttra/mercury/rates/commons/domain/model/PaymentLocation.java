package com.inttra.mercury.rates.commons.domain.model;

public enum PaymentLocation {
    ORIGIN("Origin"),
    DESTINATION("Percentage"),
    OTHER("Other");

    private final String description;

    PaymentLocation(String description) {
        this.description = description;
    }
}
