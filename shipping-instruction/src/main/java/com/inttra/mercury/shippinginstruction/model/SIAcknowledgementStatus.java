package com.inttra.mercury.shippinginstruction.model;

public enum SIAcknowledgementStatus {
    ACCEPTED("ACCEPTED"),
    REJECTED("REJECTED"),
    PENDING("PENDING"),
    NOACK("N/A");

    private String description;

    SIAcknowledgementStatus(String description) {
        this.description = description;
    }

    public static SIAcknowledgementStatus fromValue(String description) {
        for (SIAcknowledgementStatus status : SIAcknowledgementStatus.values()) {
            if (status.description.equals(description)) {
                return status;
            }
        }
        return null;
    }

    public String getDescription() {
        return this.description;
    }
}
