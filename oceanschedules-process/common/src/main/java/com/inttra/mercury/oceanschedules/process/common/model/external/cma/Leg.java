package com.inttra.mercury.oceanschedules.process.common.model.external.cma;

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
    private Transportation transportation; // Transport carrying cargo
    private Integer legTransitTime; // Transit time for this port-pair

}
