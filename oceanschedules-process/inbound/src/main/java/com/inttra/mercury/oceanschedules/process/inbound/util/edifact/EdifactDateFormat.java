package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

/**
 * This enum holds the different formats of Dates
 */
public enum EdifactDateFormat {
    CCYYMMDD("102"),
    CCYYMMDDHHMM("203");

    private final String attribute;

    private EdifactDateFormat(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}