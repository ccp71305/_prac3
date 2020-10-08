package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import lombok.Getter;

public enum WeightType {
    KGM("Kilograms"),
    LBR("Pounds");

    @Getter
    private String description;

    WeightType(String description) {
        this.description = description;
    }
}
