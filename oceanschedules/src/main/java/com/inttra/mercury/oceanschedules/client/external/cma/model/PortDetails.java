package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * CMA definition for the details about a transport departing or arriving at a port
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PortDetails {
    private PointDetails point;             // Port (unloc code)
    private TerminalDetails terminal;       // Terminal details
    private String callId;                  // Unknown
    private String date;                    // Local datetime of departure or arrival
    private String dateGmt;                 // GMT datetime of departure or arrival
    private String portCutoffDate;          // Local datetime of Port Cutoff - latest time equipment can arrival at port to be loaded
    private String portCutoffDateGmt;       // GMT datetime of Port Cutoff - latest time equipment can arrival at port to be loaded
    private String vgmCutoffDate;           // Local datetime of VGM Cutoff - latest time VGM can be given to carrier (?)
    private String vgmCutoffDateGmt;        // GMT datetime of VGM Cutoff - latest time VGM can be given to carrier (?)
    private String customsCutoffDate;       // Unknown - Local date
    private String customsCutoffDateGmt;    // Unknown - GMT date
}
