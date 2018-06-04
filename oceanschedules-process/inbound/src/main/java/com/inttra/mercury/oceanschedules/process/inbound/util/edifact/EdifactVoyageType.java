package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

/**
 * This enum holds the different types of Voyage Numbers
 */
public enum EdifactVoyageType {
    VOYAGE_NUMBER_TYPE("VON"),
    ALTERNATE_VOYAGE_NUMBER_TYPE("ZZZ");

    private final String attribute;

    private EdifactVoyageType(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}
