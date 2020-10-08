package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import lombok.Getter;

public enum VolumeType {
    FTQ("Cubic Feet"),
    MTQ("Cubic Meters");

    @Getter
    private String description;

    VolumeType(String description) {
        this.description = description;
    }
}
