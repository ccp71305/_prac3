package com.inttra.mercury.shippinginstruction.model.Common.Types;

import lombok.Getter;

public enum AirFlowType {
    CBM("CubicMetersPerHour"),
    CFT("CubicFeetPerHour");

    @Getter
    private String description;

    AirFlowType(String description) {
        this.description = description;
    }
}
