package com.inttra.mercury.oceanschedules.util;

/**
 * hold query parameters for ocean schedule search
 *
 */
public enum ScheduleSearchCriteria {

    SCACS("scacs"),
    ORIGIN_PORT("originPort"),
    DESTINATION_PORT("destinationPort"),
    SEARCH_DATE("searchDate"),
    SEARCH_DATE_TYPE("searchDateType"),
    WEEKS_OUT("weeksOut"),
    SERVICES("services"),
    VESSEL_NAME("vesselName"),
    DIRECT_ONLY("directOnly"),
    INCLUDE_NEARBY_ORIGIN_PORTS("includeNearbyOriginPorts"),
    INCLUDE_NEARBY_DESTINATION_PORTS("includeNearbyDestinationPorts");

    private final String attribute;

    private ScheduleSearchCriteria(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
