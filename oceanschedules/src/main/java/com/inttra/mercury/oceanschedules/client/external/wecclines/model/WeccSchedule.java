package com.inttra.mercury.oceanschedules.client.external.wecclines.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeccSchedule {
    private String scac;
    private String carrierName;
    private String serviceName;
    private String terminalCutoff;
    private String bkCutoff;
    private String siCutoff;
    private String hazBkCutoff;
    private String vgmCutoff;
    private String reeferCutoff;
    private String vesselName;
    private String voyageNumber;
    private String imoNumber;
    private String originUnloc;
    private String originTerminal;
    private String originDepartureDate;
    private String destinationUnloc;
    private String destinationTerminal;
    private String destinationArrivalDate;
    private Integer transitDuration; //in days
    private String scheduleType;
    private List<WeccLeg> legs;

}
