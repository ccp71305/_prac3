package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

/**
 * This enum holds the different types of Actions
 */
public enum EdifactActionType {

    CANCELLATION("1"),
    REPLACE("5"),
    ORIGINAL("9"),
    REISSUE("18");

    private final String attribute;

    private EdifactActionType(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}
