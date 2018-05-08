package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;

public enum MoveType {
    DoorToDoor("Door To Door"),
    DoorToPort("Door To Port"),
    PortToPort("Port To Port"),
    PortToDoor("Port To Door");

    @Getter
    private String description;

    MoveType(String description) {
        this.description = description;
    }
}
