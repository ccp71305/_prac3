package com.inttra.mercury.rates.commons.domain.model;

import lombok.Getter;

@Getter
public enum MoveType {
    DOOR_TO_DOOR("Door To Door", "DD"),
    DOOR_TO_PORT("Door To Port", "DP"),
    DOOR_TO_RAMP("Door To Ramp", "DR"),
    PORT_TO_PORT("Port To Port", "PP"),
    PORT_TO_DOOR("Port To Door", "PD"),
    PORT_TO_RAMP("Port To Ramp", "PR"),
    RAMP_TO_RAMP("Ramp To Ramp", "RR"),
    RAMP_TO_DOOR("Ramp To Door", "RD"),
    RAMP_TO_PORT("Ramp To Port", "RP");
    private final String description;
    private final String label;

    MoveType(String description, String label) {
        this.description = description;
        this.label = label;
    }
}

