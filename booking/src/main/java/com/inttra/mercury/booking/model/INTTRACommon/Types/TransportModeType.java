package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;

public enum TransportModeType {
    MaritimeTransport("Maritime Transport"),
    RailTransport("Rail Transport"),
    RoadTransport("Road Transport"),
    Rail_WaterTransport("Rail/Water Combined"),
    Rail_RoadTransport("Rail/Road"),
    Road_WaterTransport("Road/Water Combined"),
    InLandWaterTransport("Inland Water Transport"),
    @Deprecated
    InlandWaterTransport("Inland Water Transport");

    @Getter
    private String description;

    TransportModeType(String description) {
        this.description = description;
    }
}
