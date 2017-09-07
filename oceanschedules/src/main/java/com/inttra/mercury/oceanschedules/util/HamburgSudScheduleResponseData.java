package com.inttra.mercury.oceanschedules.util;

/**
 * This enum holds hamburg sud response attributes for schedule data
 *
 */
public enum HamburgSudScheduleResponseData {

    TRANSPORT_MODE_LINER("Liner"),
    TRANSPORT_MODE_FEEDER("Feeder"),
    TRANSPORT_NAME_FEEDER("Feeder Vessel")
    ;

    private final String attribute;

    private HamburgSudScheduleResponseData(String attribute) {
        this.attribute = attribute;
    }

    public String getAttribute() {
        return attribute;
    }
}
