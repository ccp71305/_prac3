package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;
import org.apache.http.impl.entity.LaxContentLengthStrategy;

public enum ServiceType {
    FCLFCL("FCL/FCL"),
    FCLLCL("FCL/LCL"),
    LCL("LCL");

    @Getter
    private String description;

    ServiceType(String description) {
        this.description = description;
    }
}
