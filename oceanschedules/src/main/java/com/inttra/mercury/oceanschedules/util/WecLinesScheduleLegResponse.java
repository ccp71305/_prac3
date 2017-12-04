package com.inttra.mercury.oceanschedules.util;

/**
 * This enum holds wec lines response attributes for schedule data
 *
 */
public enum WecLinesScheduleLegResponse {

    SEQUENCE("sequence"),
    SERVICE_NAME("serviceName"),
    TRANSPORT_TYPE("transportType"),
    TRANSPORT_NAME("transportName"),
    CONVEYANCE_NUMBER("conveyanceNumber"),
    TRANSPORT_ID("transportID"),
    DEPARTURE_UNLOC("departureUnloc"),
    DEPARTURE_TERMINAL("departureTerminal"),
    DEPARTURE_DATE("departureDate"),
    ARRIVAL_UNLOC("arrivalUnloc"),
    ARRIVAL_TERMINAL("arrivalTerminal"),
    ARRIVAL_DATE("arrivalDate"),
    TRANSIT_DURATION("transitDuration"),
    TRANSSHIPMENT_INDICATOR("transshipmentIndicator");

    private final String attribute;

    private WecLinesScheduleLegResponse(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
