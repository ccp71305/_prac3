package com.inttra.mercury.booking.model.INTTRACommon.Types;

public enum MarinePollutantType {

    NotMarinePollutant("Not Marine Pollutant"),
    MarinePollutant("Marine Pollutant"),
    SevereMarinePollutant("Severe Marine Pollutant");

    private String description;

    MarinePollutantType(String description) {
        this.description = description;
    }
}
