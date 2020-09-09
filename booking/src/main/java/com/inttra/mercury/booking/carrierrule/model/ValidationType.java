package com.inttra.mercury.booking.carrierrule.model;

public enum ValidationType {
    ERROR("error"),
    WARNING("warning");

    private String validationType;

    ValidationType(String validationType) {
        this.validationType = validationType;
    }

    public String getValidationType() {
        return validationType;
    }
}
