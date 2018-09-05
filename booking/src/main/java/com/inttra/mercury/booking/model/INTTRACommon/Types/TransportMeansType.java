package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;

public enum TransportMeansType {
    ContainerShip("Container Ship"),
    BulkCarrier("Bulk Carrier"),
    OceanVessel("Ocean Vessel"),
    FeederVessel("Feeder Vessel"),
    Ship("Ship"),
    Rail("Rail Express"),
    Road("Road"),
    RailOrRoad("Rail or Road"),
    Barge("Barge"),
    Truck("Truck"),
    Other("Other"),
    NotSpecified("Not Specified");

    @Getter
    private String description;

    TransportMeansType(String description) {
        this.description = description;
    }
}
