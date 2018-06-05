package com.inttra.mercury.oceanschedules.process.inbound.util.ansi;

/**
 * This enum holds the different types of Actions
 */
public enum AnsiActionType {

    CANCELLATION("1"),
    REPLACE("5"),
    ORIGINAL("9"),
    REISSUE("18");

    private final String attribute;

    private AnsiActionType(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}
