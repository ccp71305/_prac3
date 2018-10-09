package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;

public enum AtmosphereSettingType {
    Percent("Percent"),
    PercentOfMoistureInAir("Percent of Moisture in the Air");

    @Getter
    private String description;

    AtmosphereSettingType(String description) {
        this.description = description;
    }
}
