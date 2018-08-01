package com.inttra.mercury.oceanschedules.util;

/**
 * holds api resource type name values for use in the ServiceDiscoveryConfig objects
 *
 */
public enum ResourceType {

    SCHEDULE("schedule"),
    CARRIER_DATA("carrier-data"),
    GEOGRAPHY("geography"),
    GEOGRAPHY_BY_CODE("geography-by-code"),
    INTTRA_OAUTH("inttra-oauth"),
    CARRIER_ID("carrier-id");

    private final String type;

    private ResourceType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
