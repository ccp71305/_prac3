package com.inttra.mercury.commercialentity.model;

public enum ContractStatusType {
    ACTIVE("Active"),
    INACTIVE("Inactive");

    private final String value;

    ContractStatusType(String value) {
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

        for (ContractStatusType type : ContractStatusType.values()) {
            if (type.value.equalsIgnoreCase(normalizedValue)) {
                return true;
            }
        }
        return false;
    }

    public static ContractStatusType fromValue(String value) {
        String normalizedValue = value == null ? null : value.trim();
        for (ContractStatusType type : ContractStatusType.values()) {
            if (normalizedValue != null && type.value.equalsIgnoreCase(normalizedValue)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid contract status type: " + value);
    }
}
