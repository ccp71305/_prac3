package com.inttra.mercury.oceanschedules.util;

/**
 * hold query parameters for ocean schedule search
 *
 */
public enum ScheduleSearchOptionalCriteria {

    SCACS("scacs"),
    SERVICES("services"),
    VESSEL_NAME("vesselName"),
    DIRECT_ONLY("directOnly"),
    INCLUDE_NEARBY_ORIGIN_PORTS("includeNearbyOriginPorts"),
    INCLUDE_NEARBY_DESTINATION_PORTS("includeNearbyDestinationPorts")
    ;

    private final String attribute;

    private ScheduleSearchOptionalCriteria(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
