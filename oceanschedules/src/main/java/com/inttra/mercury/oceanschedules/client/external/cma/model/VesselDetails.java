package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 *  Details about the vessel for a CMA schedule
  */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class VesselDetails {
    private String code;    // Unknown - Assumed to be an internal CMA code
    private String name;    // Vessel name
    private String imo;     // IMO number (aka Lloyds number)
}
