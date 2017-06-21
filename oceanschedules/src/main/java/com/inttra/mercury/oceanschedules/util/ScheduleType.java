package com.inttra.mercury.oceanschedules.util;

/**
 * holds values for schedule type field in the schedule json contract
 *
 */
public enum ScheduleType {

    UNSPECIFIED("unspecified"),
    DIRECT("direct"),
    TRANSSHIPMENT("transshipment");

    private final String type;

    private ScheduleType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
