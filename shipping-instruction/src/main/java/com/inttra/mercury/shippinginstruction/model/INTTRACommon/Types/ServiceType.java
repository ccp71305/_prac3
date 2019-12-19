package com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types;

import lombok.Getter;

public enum ServiceType {
    FCL("FCL"), //JPV
    LCL("LCL");

    @Getter
    private String description;

    ServiceType(String description) {
        this.description = description;
    }
}
