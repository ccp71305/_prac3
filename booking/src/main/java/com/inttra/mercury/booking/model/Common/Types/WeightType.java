package com.inttra.mercury.booking.model.Common.Types;

import lombok.Getter;

public enum WeightType {
    KGM("Kilograms"),
    LBR("CubicFeet");

    @Getter
    private String description;

    WeightType(String description) {
        this.description = description;
    }
}
