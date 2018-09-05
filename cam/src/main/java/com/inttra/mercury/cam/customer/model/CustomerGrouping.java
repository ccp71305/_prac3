package com.inttra.mercury.cam.customer.model;

public enum CustomerGrouping {
    FirstLetter("First letter of the customer name.");

    private final String description;

    CustomerGrouping(String description) { this.description = description; }

    public String getDescription() {
        return description;
    }
}
