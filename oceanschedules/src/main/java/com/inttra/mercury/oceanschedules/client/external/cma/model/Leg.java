package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * CMA definition for a leg (Origin to Destination ports)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Leg {
    private PortDetails pointFrom;  // Origin Port Details
    private PortDetails pointTo;    // Destination Port Details
    private VesselDetails vessel;   // Vessel details
    private String voyageReference; // Voyage number
    private ServiceDetails service; // Service details
    private String transportMode;   // Transport type (RAIL, null assumed to be ocean vessel)
    private Integer legTransitTime; // Transit time for this port-pair

    public boolean hasVessel() {
        return vessel != null;
    }

    public boolean hasService() {
        return service != null;
    }
}
