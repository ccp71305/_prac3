package com.inttra.mercury.booking.outbound.email.subject;

public enum ValidationTypeForEmail {
    errorOnly("errorOnly"),
    warningOnly("warningOnly"),
    errorAndWarning("errorAndWarning"),
    none("none");

    private String emailType;

    ValidationTypeForEmail(String emailType) {
        this.emailType = emailType;
    }

    public String getEmailType() {
        return emailType;
    }
}
