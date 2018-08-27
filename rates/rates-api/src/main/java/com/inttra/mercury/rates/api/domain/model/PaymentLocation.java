package com.inttra.mercury.rates.api.domain.model;

public enum PaymentLocation {
    ORIGIN("Origin"),
    DESTINATION("Percentage"),
    OTHER("Other");

    private final String description;

    PaymentLocation(String description) {
        this.description = description;
    }
}
