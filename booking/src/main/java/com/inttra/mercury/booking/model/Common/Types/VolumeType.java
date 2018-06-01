package com.inttra.mercury.booking.model.Common.Types;

import lombok.Getter;

public enum VolumeType {
    FTQ("CubicFeet"),
    MTQ("CubicMeters");

    @Getter
    private String description;

    VolumeType(String description) {
        this.description = description;
    }
}
