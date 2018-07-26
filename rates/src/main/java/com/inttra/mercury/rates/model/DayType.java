package com.inttra.mercury.rates.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum DayType {
    @JsonProperty(value="Calendar")
    CALENDAR("Calendar"),
    @JsonProperty(value="Working")
    WORKING("Working");

    private String description;

    DayType(String description) {
        this.description = description;
    }
}
