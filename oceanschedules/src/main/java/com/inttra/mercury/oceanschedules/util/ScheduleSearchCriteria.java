package com.inttra.mercury.oceanschedules.util;

/**
 *
 *
 */
public enum ScheduleSearchCriteria {

    SCAC("scac"),
    ORIGIN_PORT("originPort"),
    DEST_PORT("destPort"),
    DATE("date"),
    DATE_TYPE("dateType"),
    DURATION("duration"),
    SERVICE_NAME("serviceName"),
    VESSEL_NAME("vesselName"),
    DIRECT_ONLY("directOnly"),
    NEARBY_PORTS("nearbyPorts");

    private final String attribute;

    private ScheduleSearchCriteria(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
