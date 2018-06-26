package com.inttra.mercury.rates.model;

import lombok.Getter;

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
    @Getter
    private String description;

    @Getter
    private String label;

    MoveType(String description, String label) {
        this.description = description;
        this.label = label;
    }

}

