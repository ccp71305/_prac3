package com.inttra.mercury.oceanschedules.process.inbound.util;

/**
 * This enum holds the different types of Actions
 */
public enum CanonicalActionType {

    CANCELLATION("Cancellation"),
    REPLACE("Replace"),
    ORIGINAL("Original"),
    REISSUE("Reissue");

    private final String attribute;

    private CanonicalActionType(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}