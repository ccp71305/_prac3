package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Transportation {
    public static final String VESSEL_TYPE = "Vessel";

    private String transportationPhase;
    private String meanOfTransport;
    private Vehicle vehicule;
    private Voyage voyage;

    @JsonIgnore
    public boolean isVessel() {
        return vehicule != null
                && VESSEL_TYPE.equalsIgnoreCase(vehicule.getVehiculeType())
                && VESSEL_TYPE.equalsIgnoreCase(getMeanOfTransport());
    }
}
