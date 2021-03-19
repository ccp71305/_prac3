package com.inttra.mercury.shippinginstruction.model.Common.Types;

import lombok.Getter;

public enum DangerType {
    GreatDanger("1 (Great Danger)"),
    MediumDanger("2 (Medium Danger)"),
    MinorDanger("3 (Minor Danger)");

    @Getter
    private String description;

    DangerType(String description) {
        this.description = description;
    }
}
