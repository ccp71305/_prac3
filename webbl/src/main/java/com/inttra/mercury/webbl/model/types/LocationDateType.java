package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum LocationDateType {
    BLReleaseDate(1),
    PortOfLoadDate(2);

    @Getter
    private final int id;

    LocationDateType(int id) {
        this.id = id;
    }

    public static LocationDateType fromValue(int id) {
        for (LocationDateType locationDateType : LocationDateType.values()) {
            if (locationDateType.id == id) {
                return locationDateType;
            }
        }
        throw new IllegalArgumentException();
    }
}