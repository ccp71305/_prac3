package com.inttra.mercury.blfeed.model.types;

import lombok.Getter;

public enum WeightType {
    KGM(3, "Kilograms"),
    LBR(4, "Pounds");

    @Getter
    private String description;

    @Getter
    private int id;

    WeightType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static WeightType fromValue(int id) {
        for (WeightType weightType : WeightType.values()) {
            if (weightType.id == id) {
                return weightType;
            }
        }
        throw new IllegalArgumentException();
    }
}