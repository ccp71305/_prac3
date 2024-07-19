package com.inttra.mercury.webbl.model.subscription;

import lombok.Getter;

public enum TargetType {

    CONTEXT_CODE("Context Code", ValueType.CONTEXT_CODE);

    @Getter
    private final String description;
    private final ValueType[] supportedValueTypes;

    TargetType(String description, ValueType... supportedTypes) {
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
