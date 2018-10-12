package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;

public enum DangerType {
    GreatDanger("Great Danger"),
    MediumDanger("Medium Danger"),
    MinorDanger("Minor Danger");

    @Getter
    private String description;

    DangerType(String description) {
        this.description = description;
    }
}
