package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum TemperatureType {
    CEL(1, "Centigrade"),
    FAH(2, "Fahrenheit");

    @Getter
    private final int id;

    @Getter
    private final String description;

    TemperatureType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static TemperatureType fromValue(int id) {
        for (TemperatureType temperatureType : TemperatureType.values()) {
            if (temperatureType.id == id) {
                return temperatureType;
            }
        }
        throw new IllegalArgumentException();
    }
}