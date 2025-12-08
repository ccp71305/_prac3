package com.inttra.mercury.cargo.visibility.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;

@JsonIgnoreProperties(ignoreUnknown = true)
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
    Truck("Truck"), // Deprecated. TODO: Not removed as there could be existing records. Remove in 6 months
    Other("Other"),
    NotSpecified("Not Specified");

    @Getter
    private String description;

    TransportMeansType(String description) {
        this.description = description;
    }
}
