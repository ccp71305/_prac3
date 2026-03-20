package com.inttra.mercury.commercialentity.model;

public enum CommericalEntityStatusType {
    ACTIVE("Active"),
    INACTIVE("Inactive");

    private final String value;

    CommericalEntityStatusType(String value) {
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

        for (CommericalEntityStatusType type : CommericalEntityStatusType.values()) {
            if (type.value.equalsIgnoreCase(normalizedValue)) {
                return true;
            }
        }
        return false;
    }

    public static CommericalEntityStatusType fromValue(String value) {
        String normalizedValue = value == null ? null : value.trim();
        for (CommericalEntityStatusType type : CommericalEntityStatusType.values()) {
            if (normalizedValue != null && type.value.equalsIgnoreCase(normalizedValue)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid commercial entity status type: " + value);
    }
}
