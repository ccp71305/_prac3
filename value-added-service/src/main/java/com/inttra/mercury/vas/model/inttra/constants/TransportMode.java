package com.inttra.mercury.vas.model.inttra.constants;

public enum TransportMode {

    MaritimeTransport("Maritime Transport"),
    RailTransport("Rail Transport"),
    RoadTransport("Road Transport"),
    RailWaterTransport("Rail/Water Combined"),
    RailRoadTransport("Rail/Road"),
    RoadWaterTransport("Road/Water Combined"),
    InlandWaterTransport("Inland Water Transport");

    private final String description;

    TransportMode(String description) {
        this.description = description;
    }


}
