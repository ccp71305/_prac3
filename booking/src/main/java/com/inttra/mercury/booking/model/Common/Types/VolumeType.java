package com.inttra.mercury.booking.model.Common.Types;

import lombok.Getter;

public enum VolumeType {
    FTQ("CubicFeet"),
    MTQ("CubicMeters"),
    GAL("Gallons"),
    LTR("Liters");

    @Getter
    private String description;

    VolumeType(String description) {
        this.description = description;
    }
}
