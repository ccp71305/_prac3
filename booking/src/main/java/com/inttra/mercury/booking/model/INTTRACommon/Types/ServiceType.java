package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;

public enum ServiceType {
    FCLFCL("FCL/FCL"),
    LCLLCL("LCL/LCL");

    @Getter
    private String description;

    ServiceType(String description) {
        this.description = description;
    }
}
