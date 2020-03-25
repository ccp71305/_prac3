package com.inttra.mercury.blfeed.model.types;

import lombok.Getter;

public enum TemperatureType {
    CEL(1, "Centigrade"),
    FAH(2, "Fahrenheit");

    @Getter
    private int id;

    @Getter
    private String description;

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