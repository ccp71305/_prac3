package com.inttra.mercury.rates.model;

public enum DayType {
    CALENDAR("Calendar"),
    WORKING("Working");

    private String description;

    private DayType(String description) {
        this.description = description;
    }
}
