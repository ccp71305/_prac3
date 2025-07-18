package com.inttra.mercury.webbl.model;

import lombok.Getter;

public enum IndicatorType {

    Y(1),
    N(2),
    U(3);

    @Getter
    private final int value;

    IndicatorType(int value) {
        this.value = value;
    }

    final static IndicatorType fromValue(int value) {
        for (IndicatorType type : IndicatorType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid value: " + value);
    }
}
