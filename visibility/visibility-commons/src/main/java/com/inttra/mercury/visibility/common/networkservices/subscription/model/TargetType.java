package com.inttra.mercury.visibility.common.networkservices.subscription.model;

import lombok.Getter;

public enum TargetType {
    CONTEXT_CODE("Context Code", ValueType.CONTEXT_CODE),
    EVENT_CODE("EVENT CODE", ValueType.EVENT_CODE),
    BOOKER("BOOKER",ValueType.INTTRA_COMPANY_ID);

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
