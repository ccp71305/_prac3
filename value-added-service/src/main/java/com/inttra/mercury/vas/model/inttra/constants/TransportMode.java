package com.inttra.mercury.vas.model.inttra.constants;

import com.mysql.cj.x.protobuf.MysqlxDatatypes;
import lombok.Getter;

public enum TransportMode {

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

    private String description;

    TransportMode(String description) {
        this.description = description;
    }


}
