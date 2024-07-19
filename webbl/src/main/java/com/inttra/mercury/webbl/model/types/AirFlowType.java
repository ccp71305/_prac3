package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum AirFlowType {
    CBM(7, "CubicMetersPerHour");

    @Getter
    private final int id;

    @Getter
    private final String description;

    AirFlowType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static AirFlowType fromValue(int id) {
        for (AirFlowType airFlowType : AirFlowType.values()) {
            if (airFlowType.id == id) {
                return airFlowType;
            }
        }
        throw new IllegalArgumentException();
    }
}
