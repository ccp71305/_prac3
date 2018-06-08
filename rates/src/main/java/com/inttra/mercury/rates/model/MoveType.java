package com.inttra.mercury.rates.model;

import lombok.Getter;

public enum MoveType {
    DOORTODOOR("Door To Door", "DD"),
    DOORTOPORT("Door To Port", "DP"),
    PORTTOPORT("Port To Port", "PP"),
    PORTTODOR("Port To Door", "PD");

    @Getter
    private String description;

    @Getter
    private String label;

    MoveType(String description, String label) {
        this.description = description;
        this.label = label;
    }

}

