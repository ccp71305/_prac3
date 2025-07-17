package com.inttra.mercury.oceanschedules.process.common.model;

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

    public static ActionType fromAttribute(String attribute) {
        for (ActionType actionType : ActionType.values()) {
            if (actionType.getAttribute().equalsIgnoreCase(attribute)) {
                return actionType;
            }
        }
        throw new IllegalArgumentException("No matching ActionType found for attribute: " + attribute);
    }

}