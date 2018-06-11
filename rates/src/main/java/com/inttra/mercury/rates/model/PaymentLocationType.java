package com.inttra.mercury.rates.model;

public enum PaymentLocationType {
    ORIGIN("Origin"),
    DESTINATION("Percentage"),
    OTHER("Other");

    private String description;

    private PaymentLocationType(String description) {
        this.description = description;
    }
}
