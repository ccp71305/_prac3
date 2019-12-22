package com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types;

import lombok.Getter;

public enum MoveType {
    DoorToDoor("Door To Door", "DD"),
    DoorToPort("Door To Port", "DP"),
    PortToPort("Port To Port", "PP"),
    PortToDoor("Port To Door", "PD");

    @Getter
    private String description;

    @Getter
    private String label;

    MoveType(String description, String label) {
        this.description = description;
        this.label = label;
    }
}
