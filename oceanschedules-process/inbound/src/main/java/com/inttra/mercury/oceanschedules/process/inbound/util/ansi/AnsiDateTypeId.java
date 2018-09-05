package com.inttra.mercury.oceanschedules.process.inbound.util.ansi;

public enum AnsiDateTypeId {
    ESTIMATED_DEPARTURE("369"),
    ACTUAL_DEPARTURE("370"),
    ESTIMATED_ARRIVAL("371"),
    ACTUAL_ARRIVAL("372");
    private final String attribute;
    private AnsiDateTypeId(String attribute) { this.attribute = attribute; }
    public String getAttribute() { return attribute; }
}
