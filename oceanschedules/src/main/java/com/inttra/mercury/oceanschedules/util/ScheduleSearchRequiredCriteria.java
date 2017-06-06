package com.inttra.mercury.oceanschedules.util;

/**
 * hold query parameters for ocean schedule search
 *
 */
public enum ScheduleSearchRequiredCriteria {

    SCACS("scacs"),
    ORIGIN_PORT("originPort"),
    DESTINATION_PORT("destinationPort"),
    SEARCH_DATE("searchDate"),
    SEARCH_DATE_TYPE("searchDateType"),
    WEEKS_OUT("weeksOut");

    private final String attribute;

    private ScheduleSearchRequiredCriteria(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
