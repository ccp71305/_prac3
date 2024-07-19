package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum TransportStageType {
    MainCarriage(2),
    PreCarriage(3),
    OnCarriage(4);

    @Getter
    private final int id;

    TransportStageType(int id) {
        this.id = id;
    }

    public static TransportStageType fromValue(int id) {
        for (TransportStageType transportStageType : TransportStageType.values()) {
            if (transportStageType.id == id) {
                return transportStageType;
            }
        }
        throw new IllegalArgumentException();
    }
}