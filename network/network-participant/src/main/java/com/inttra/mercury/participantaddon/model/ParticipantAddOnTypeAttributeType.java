
package com.inttra.mercury.participantaddon.model;

import org.apache.commons.lang3.StringUtils;

public enum ParticipantAddOnTypeAttributeType {
    ENROLLED_DATE("EnrolledDate"),
    DECLINED_DATE("DeclinedDate"),
    CONFIRMED_DATE("ConfirmedDate"),
    STATUS_REASON("StatusReason");

    private final String value;

    ParticipantAddOnTypeAttributeType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;

    }

    public static boolean isValid(String value) {
        if (StringUtils.isBlank(value)) {
            return false;
        }
        String trimmed = value.trim();
        for (ParticipantAddOnTypeAttributeType attr : values()) {
            if (attr.getValue().equalsIgnoreCase(trimmed) || attr.name().equalsIgnoreCase(trimmed)) {
                return true;
            }
        }
        return false;
    }

    public static ParticipantAddOnTypeAttributeType fromString(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        String trimmed = value.trim();
        for (ParticipantAddOnTypeAttributeType attr : values()) {
            if (attr.getValue().equalsIgnoreCase(trimmed) || attr.name().equalsIgnoreCase(trimmed)) {
                return attr;
            }
        }
        return null;
    }

}
