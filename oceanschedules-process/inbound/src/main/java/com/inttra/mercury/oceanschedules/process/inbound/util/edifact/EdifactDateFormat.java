package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

/**
 * This enum holds the different formats of Dates
 */
public enum EdifactDateFormat {
    CCYYMMDD("102", "CCYYMMDD"),
    CCYYMMDDHHMM("203","CCYYMMDDHHMM");

    private final String attribute;
    private final String format;

    private EdifactDateFormat(String attribute, String format) {
        this.attribute = attribute;
        this.format = format;
    }

    public String getAttribute() { return attribute; }
    public String getFormat() { return format; }
}