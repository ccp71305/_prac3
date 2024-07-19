package com.inttra.mercury.webbl.validation;

public enum ValidationType {
    ERROR("error"),
    WARNING("warning");

    private final String validationType;

    ValidationType(String validationType) {
        this.validationType = validationType;
    }

    public String getValidationType() {
        return validationType;
    }
}
