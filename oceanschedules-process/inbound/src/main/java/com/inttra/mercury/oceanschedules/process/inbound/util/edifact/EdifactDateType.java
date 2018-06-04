package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

/**
 * This enum holds the different types of Dates
 */
public enum EdifactDateType {

    ESTIMATED_ARRIVAL_DATE("132"),
    ACTUAL_ARRIVAL_DATE("178"),
    ESTIMATED_DEPARTURE_DATE("133"),
    ACTUAL_DEPARTURE_DATE("186");

    private final String attribute;

    private EdifactDateType(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}