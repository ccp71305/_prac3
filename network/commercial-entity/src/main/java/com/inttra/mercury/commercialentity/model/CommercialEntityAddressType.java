package com.inttra.mercury.commercialentity.model;

public enum CommercialEntityAddressType {
    BILLING("Billing"),
    SHIP_TO("Ship_To");

    private final String value;

    CommercialEntityAddressType(String value) {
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

        for (CommercialEntityAddressType type : CommercialEntityAddressType.values()) {
            if (type.value.equalsIgnoreCase(normalizedValue)) {
                return true;
            }
        }
        return false;
    }

    public static CommercialEntityAddressType fromValue(String value) {
        String normalizedValue = value == null ? null : value.trim();
        for (CommercialEntityAddressType type : CommercialEntityAddressType.values()) {
            if (normalizedValue != null && type.value.equalsIgnoreCase(normalizedValue)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid address type: " + value);
    }
}
