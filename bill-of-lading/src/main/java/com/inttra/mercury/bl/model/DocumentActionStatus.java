package com.inttra.mercury.bl.model;

public enum DocumentActionStatus {
    ISSUED("Issued"),
    TRANSFERRED("Transferred"),
    SURRENDERED("Surrendered");

    DocumentActionStatus(String description) {
        this.description = description;
    }

    private String description;

    public String getDescription() {
        return this.description;
    }

}
