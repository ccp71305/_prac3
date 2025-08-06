package com.inttra.mercury.webbl.model.subscription;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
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

    @JsonValue
    public String getDescription() {
        return description;
    }

    @JsonCreator
    public static TargetType fromDescription(String description) {
        for (TargetType targetType : values()) {
            if (targetType.getDescription().equalsIgnoreCase(description) || targetType.name().equalsIgnoreCase(description)) {
                return targetType;
            }
        }
        throw new IllegalArgumentException("Unknown TargetType: " + description);
    }
}
