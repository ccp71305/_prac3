package com.inttra.mercury.blfeed.model.types;

import lombok.Getter;

public enum TransportMeansType {
    Ship(1, "Ship"),
    OceanVessel(2, "Ocean Vessel"),
    Barge(3, "Barge"),
    Rail(4, "Rail Express"),
    Truck(5, "Truck"),
    ContainerShip(6, "Container Ship");

    @Getter
    private String description;

    @Getter
    private int id;

    TransportMeansType(int id, String description) {
        this.description = description;
        this.id = id;
    }

    public static TransportMeansType fromValue(int id) {
        for (TransportMeansType transportMeansType : TransportMeansType.values()) {
            if (transportMeansType.id == id) {
                return transportMeansType;
            }
        }
        throw new IllegalArgumentException();
    }
}