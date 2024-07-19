package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum MoveType {
    PortToPort(1, "Port To Port"),
    DoorToPort(2, "Door To Port"),
    PortToDoor(3, "Port To Door"),
    DoorToDoor(4, "Door To Door");

    @Getter
    private final String description;

    @Getter
    private final int id;

    MoveType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static MoveType fromValue(int id) {
        for (MoveType moveType : MoveType.values()) {
            if (moveType.id == id) {
                return moveType;
            }
        }
        throw new IllegalArgumentException();
    }
}