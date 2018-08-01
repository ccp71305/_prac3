package com.inttra.mercury.rates.domain.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum DayType {
    @JsonProperty(value="Calendar")
    CALENDAR("Calendar"),
    @JsonProperty(value="Working")
    WORKING("Working");

    private final String description;

    DayType(String description) {
        this.description = description;
    }
}
