package com.inttra.mercury.oceanschedules.client.external.hamburgsud.model;

import lombok.Data;

@Data
public class HsLeg {
    private HsPort from;
    private HsPort to;
    private HsVessel vessel;
    private String transportMode;
    private boolean transshipment;
    private String cargoCutOffLT;
    private String cargoCutOffUTC;
    private String expectedDepartureLT;
    private String expectedDepartureUTC;
    private String expectedArrivalLT;
    private String expectedArrivalUTC;
    private String cargoAvailabilityLT;
}
