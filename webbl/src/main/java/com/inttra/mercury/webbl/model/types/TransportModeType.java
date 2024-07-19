package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum TransportModeType {
    MaritimeTransport(1, "Maritime Transport"),
    RailTransport(2, "Rail Transport"),
    RoadTransport(3, "Road Transport"),
    InlandWaterTransport(4, "Inland Water Transport"),
    Rail_WaterTransport(5, "Rail/Water Combined"),
    Road_WaterTransport(6, "Road/Water Combined"),
    Rail_RoadTransport(7, "Rail/Road");

    @Getter
    private final int id;

    @Getter
    private final String description;

    TransportModeType(int id, String description) {
        this.description = description;
        this.id = id;
    }

    public static TransportModeType fromValue(int id) {
        for (TransportModeType transportModeType : TransportModeType.values()) {
            if (transportModeType.id == id) {
                return transportModeType;
            }
        }
        throw new IllegalArgumentException();
    }
}