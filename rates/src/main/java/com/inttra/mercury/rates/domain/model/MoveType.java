package com.inttra.mercury.rates.domain.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

public enum MoveType {
    @JsonProperty(value="DoorToDoor")
    DOORTODOOR("Door To Door", "DD"),
    @JsonProperty(value="DoorToPort")
    DOORTOPORT("Door To Port", "DP"),
    @JsonProperty(value="DoorToRamp")
    DOORTORAMP("Door To Ramp", "DR"),
    @JsonProperty(value="PortToPort")
    PORTTOPORT("Port To Port", "PP"),
    @JsonProperty(value="PortToDoor")
    PORTTODOOR("Port To Door", "PD"),
    @JsonProperty(value="PortToRamp")
    PORTTORAMP("Port TO Ramp", "PR"),
    @JsonProperty(value="RampToRamp")
    RAMPTORAMP("Ramp To Ramp", "RR"),
    @JsonProperty(value="RampToDoor")
    RAMPTODOOR("Ramp To Door", "RD"),
    @JsonProperty(value="RampToPort")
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

