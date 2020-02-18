package com.inttra.mercury.blfeed.model.types;

import lombok.Getter;

public enum AirFlowType {
    CBM(7, "CubicMetersPerHour");

    @Getter
    private int id;

    @Getter
    private String description;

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
