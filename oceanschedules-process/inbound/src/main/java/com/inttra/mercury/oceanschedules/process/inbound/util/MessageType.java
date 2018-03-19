package com.inttra.mercury.oceanschedules.process.inbound.util;

/**
 * This enum holds the different types of Messages
 */
public enum MessageType {

    EDIFACT("EDIFACT"),
    ANSI("X12");

    private final String attribute;

    private MessageType(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}
