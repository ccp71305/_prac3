package com.inttra.mercury.rates.commons.domain.model;

public enum DayType {
    CALENDAR("Calendar"),
    WORKING("Working");

    private final String description;

    DayType(String description) {
        this.description = description;
    }
}
