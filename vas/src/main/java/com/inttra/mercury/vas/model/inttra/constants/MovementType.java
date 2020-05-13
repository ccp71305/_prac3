package com.inttra.mercury.vas.model.inttra.constants;

import java.util.HashMap;
import java.util.Map;

public enum MovementType {
    DOOR_DOOR("1"),
    DOOR_PORT("2"),
    PORT_DOOR("3"),
    PORT_PORT("4");

    private static final Map<String, MovementType> MOVEMENT_TYPE_BY_VALUE = new HashMap<>();
    static {
        for (MovementType movementType : values()) {
            MOVEMENT_TYPE_BY_VALUE.put(movementType.value, movementType);
        }
    }

    private final String value;

    MovementType(String value) {
        this.value = value;
    }

    public static MovementType getByValue(String value) {
        return MOVEMENT_TYPE_BY_VALUE.get(value);
    }

}
