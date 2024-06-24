package com.inttra.mercury.common.Subscription;

import lombok.Getter;

public enum TargetType {

    TRANSACTION_PARTY("Transaction Party", ValueType.INTTRA_COMPANY_ID),
    TRANSACTION_PARTY_WO_4F("Transaction Party WO 4F", ValueType.INTTRA_COMPANY_ID),
    EVENT_CODE("EVENT CODE", ValueType.EVENT_CODE);

    @Getter
    private String description;
    private ValueType[] supportedValueTypes;

    private TargetType(String description, ValueType... supportedTypes) {
        this.description = description;
        this.supportedValueTypes = supportedTypes;
    }

    public static TargetType convertEnum(String description) {
        for (TargetType v : values()) {
            if (v.getDescription().equalsIgnoreCase(description)) return v;
        }
        throw new IllegalArgumentException();
    }
}
