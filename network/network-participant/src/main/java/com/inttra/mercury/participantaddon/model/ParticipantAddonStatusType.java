
package com.inttra.mercury.participantaddon.model;

import org.apache.commons.lang3.StringUtils;

public enum ParticipantAddonStatusType {
    NOT_ENROLLED("Not Enrolled"),
    ENROLLED("Enrolled"),
    DECLINED("Declined"),
    CONFIRMED("Confirmed");

    private final String value;

    ParticipantAddonStatusType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }

    public static boolean isValid(String status) {
        if (StringUtils.isEmpty(status)) {
            return false;
        }
        for (ParticipantAddonStatusType type : values()) {
            if (type.getValue().equalsIgnoreCase(status.trim()) || type.name().equalsIgnoreCase(status.trim())) {
                return true;
            }
        }
        return false;
    }

    public static ParticipantAddonStatusType fromString(String status) {
        if (StringUtils.isEmpty(status)) {
            return null;
        }
        String trimmed = status.trim();
        for (ParticipantAddonStatusType type : values()) {
            if (type.getValue().equalsIgnoreCase(trimmed) || type.name().equalsIgnoreCase(trimmed)) {
                return type;
            }
        }
        return null;
    }

}
