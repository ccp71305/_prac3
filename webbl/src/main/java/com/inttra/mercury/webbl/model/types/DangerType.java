package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum DangerType {
    GreatDanger(1, "Great Danger"),
    MediumDanger(2, "Medium Danger"),
    MinorDanger(3, "Minor Danger");

    @Getter
    private final String description;

    @Getter
    private final int id;

    DangerType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static DangerType fromValue(int id) {
        for (DangerType dangerType : DangerType.values()) {
            if (dangerType.id == id) {
                return dangerType;
            }
        }
        throw new IllegalArgumentException();
    }
}