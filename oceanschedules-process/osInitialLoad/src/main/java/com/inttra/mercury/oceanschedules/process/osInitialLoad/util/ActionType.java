package com.inttra.mercury.oceanschedules.process.osInitialLoad.util;

/**
 * This enum holds the different types of Actions
 */
public enum ActionType {

    CANCELLATION("Cancellation"),
    REPLACE("Replace"),
    ORIGINAL("Original"),
    REISSUE("Reissue");

    private final String attribute;

    private ActionType(String attribute) { this.attribute = attribute; }

    public String getAttribute() { return attribute; }
}