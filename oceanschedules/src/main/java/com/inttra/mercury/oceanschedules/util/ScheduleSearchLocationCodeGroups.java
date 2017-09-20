package com.inttra.mercury.oceanschedules.util;

/**
 * Enumerates field names to be added to query parameters for Schedule Service
 * Identifies lists of location codes
 */
public enum ScheduleSearchLocationCodeGroups {
    NEARBY("nearbyPortsList"),
    ALTERNATE("alternateCodesList");

    private final String attribute;

    private ScheduleSearchLocationCodeGroups(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
