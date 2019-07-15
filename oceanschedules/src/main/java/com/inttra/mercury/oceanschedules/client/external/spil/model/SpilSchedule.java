package com.inttra.mercury.oceanschedules.client.external.spil.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Port pair (schedule) representation for SPIL
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class SpilSchedule {
    private String scac;
    private String carrierName;
    private String serviceName;
    private String imoNumber;
    private String vesselName;
    private String voyageNumber;
    private String originUnloc;
    private String originTerminal;
    private String originDepartureDate;
    private String destinationUnloc;
    private String destinationTerminal;
    private String destinationArrivalDate;
    private String transitDuration;

    private String terminalCutoff;
    private String hazBkCutoff;
    private String reeferCutoff;
    private String bkCutoff;
    private String vgmCutoff;
    private String siCutoff;
    private Object legs;      // Do not have documentation as to what this field actually is. Asking Product team for details
}
