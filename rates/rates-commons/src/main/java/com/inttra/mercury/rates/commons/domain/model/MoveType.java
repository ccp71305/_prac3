package com.inttra.mercury.rates.commons.domain.model;

import lombok.Getter;

@Getter
public enum MoveType {
    DOORTODOOR("Door To Door", "DD"),
    DOORTOPORT("Door To Port", "DP"),
    DOORTORAMP("Door To Ramp", "DR"),
    PORTTOPORT("Port To Port", "PP"),
    PORTTODOOR("Port To Door", "PD"),
    PORTTORAMP("Port TO Ramp", "PR"),
    RAMPTORAMP("Ramp To Ramp", "RR"),
    RAMPTODOOR("Ramp To Door", "RD"),
    RAMPTOPORT("Ramp To Port", "RP");
    private final String description;
    private final String label;

    MoveType(String description, String label) {
        this.description = description;
        this.label = label;
    }
}

