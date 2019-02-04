package com.inttra.mercury.rates.commons.domain.model;

import lombok.Getter;

@Getter
public enum ServiceModeLocation {
    PORT("Port"),
    DOOR("Door"),
    RAMP("Ramp");
    private final String code;

    ServiceModeLocation(String code) {
        this.code = code;
    }
}
