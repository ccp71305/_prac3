package com.inttra.mercury.webbl.model;

public enum NotificationEventType {
    APPROVAL,
    ARRIVAL,
    ALL,
    CHANGEREQUEST,
    ERROR,
    WORKFLOW;

    public static NotificationEventType fromString(String value) {
        for (NotificationEventType type : NotificationEventType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown NotificationEventType: " + value);
    }
}
