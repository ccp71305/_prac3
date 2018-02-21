package com.inttra.mercury.oceanschedules.process.inbound.util;

/**
 * This enum holds the different types of Voyage Numbers
 */
public enum VoyageType {
    VOYAGE_NUMBER_TYPE("VON"),
    ALTERNATE_VOYAGE_NUMBER_TYPE("ZZZ");

    private final String attribute;

    private VoyageType(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}
