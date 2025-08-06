package com.inttra.mercury.oceanschedules.process.common.model.external.cma;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * CMA definition for the details about a transport departing or arriving at a port
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PortDetails {
    private Location location;              // Port details (unloc code)
    private String callId;                  // CMA internal id for port
    private String departureDateLocal;      // Local datetime of departure or arrival
    private String departureDateGmt;        // GMT datetime of departure or arrival
    private String portCutoffDate;          // Local datetime of Port Cutoff - latest time equipment can arrival at port to be loaded
    private String portCutoffDateGmt;       // GMT datetime of Port Cutoff - latest time equipment can arrival at port to be loaded
    private String vgmCutoffDate;           // Local datetime of VGM Cutoff - latest time VGM can be given to carrier (?)
    private String vgmCutoffDateGmt;        // GMT datetime of VGM Cutoff - latest time VGM can be given to carrier (?)
    private String customsCutoffDate;       // Unknown - Local date
    private String customsCutoffDateGmt;    // Unknown - GMT date
    private String arrivalDateLocal;        // Local datetime of arrival
    private String arrivalDateGmt;          // GMT datetime of arrival
    private CutOff cutOff;                  // CutOff dates
}
