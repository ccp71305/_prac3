package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;

public enum MarinePollutantType {

    NotMarinePollutant("Not Marine Pollutant"),
    MarinePollutant("Marine Pollutant"),
    SevereMarinePollutant("Severe Marine Pollutant");

    @Getter
    private String description;

    MarinePollutantType(String description) {
        this.description = description;
    }
}
