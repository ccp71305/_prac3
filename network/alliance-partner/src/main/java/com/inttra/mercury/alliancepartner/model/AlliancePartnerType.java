package com.inttra.mercury.alliancepartner.model;

public enum AlliancePartnerType {
    RESELLER("Reseller"),
    INTERMEDIARY("Intermediary");

    private final String value;

    AlliancePartnerType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static boolean isValid(String value) {
        String normalizedValue = value == null ? null : value.trim();
        if (normalizedValue == null || normalizedValue.isEmpty()) {
            return false;
        }

        for (AlliancePartnerType type : AlliancePartnerType.values()) {
            if (type.value.equalsIgnoreCase(normalizedValue)) {
                return true;
            }
        }
        return false;
    }

    public static String normalize(String value) {
        return fromValue(value).getValue();
    }

    public static AlliancePartnerType fromValue(String value) {
        String normalizedValue = value == null ? null : value.trim();
        for (AlliancePartnerType type : AlliancePartnerType.values()) {
            if (normalizedValue != null && type.value.equalsIgnoreCase(normalizedValue)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid alliance partner type: " + value);
    }
}