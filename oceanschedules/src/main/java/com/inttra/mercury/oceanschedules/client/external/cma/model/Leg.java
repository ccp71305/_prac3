package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Leg {
    private PortDetails pointFrom;
    private PortDetails pointTo;
    private VesselDetails vessel;
    private String voyageReference;
    private ServiceDetails service;
    private String transportMode;
    private Integer legTransitTime;

    public boolean hasVessel() {
        return vessel != null;
    }

    public boolean hasService() {
        return service != null;
    }
}
