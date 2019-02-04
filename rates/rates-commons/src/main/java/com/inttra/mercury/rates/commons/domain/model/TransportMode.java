package com.inttra.mercury.rates.commons.domain.model;

import lombok.Getter;

@Getter
public enum TransportMode {
    RAIL("Rail"),
    TRUCK("Truck"),
    BARGE("Barge"),
    RAIL_TRUCK("Rail+Truck"),
    BARGE_TRUCK("Barge+Truck");

    private final String code;

    TransportMode(String code) {
        this.code = code;
    }
}
