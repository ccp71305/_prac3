package com.inttra.mercury.commercialentity.model;

public enum CommercialEntityContactType {
    BUSINESS("Business"),
    TECHNICAL("Technical");

    private final String value;

    CommercialEntityContactType(String value) {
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

        for (CommercialEntityContactType type : CommercialEntityContactType.values()) {
            if (type.value.equalsIgnoreCase(normalizedValue)) {
                return true;
            }
        }
        return false;
    }

    public static CommercialEntityContactType fromValue(String value) {
        String normalizedValue = value == null ? null : value.trim();
        for (CommercialEntityContactType type : CommercialEntityContactType.values()) {
            if (normalizedValue != null && type.value.equalsIgnoreCase(normalizedValue)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid contact type: " + value);
    }
}
