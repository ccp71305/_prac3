package com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types;

import lombok.Getter;

public enum TransportModeType {
    MaritimeTransport("Maritime Transport"),
    RailTransport("Rail Transport"),
    RoadTransport("Road Transport"),
    InlandWaterTransport("Inland Water Transport"),
    Rail_WaterTransport("Rail/Water Combined"),
    Rail_RoadTransport("Rail/Road"),
    Road_WaterTransport("Road/Water Combined");

    @Getter
    private String description;

    TransportModeType(String description) {
        this.description = description;
    }
}
