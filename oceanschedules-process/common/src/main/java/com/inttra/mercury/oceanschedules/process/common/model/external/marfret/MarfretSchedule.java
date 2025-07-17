package com.inttra.mercury.oceanschedules.process.common.model.external.marfret;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MarfretSchedule {
    private String carrierName;
    private String scac;
    private String serviceName;
    private String vesselName;
    private String imoNumber;
    private String voyageNumber;
    private String originUnloc;
    private String originTerminal;
    private String originCityName;
    private String originCountry;
    private String originSubdivision;
    private String originDepartureDate;
    private String destinationUnloc;
    private String destinationTerminal;
    private String destinationCityName;
    private String destinationCountry;
    private String destinationSubdivision;
    private String destinationArrivalDate;
    private String terminalCutoff;
    private String bkCutoff;
    private String hazBkCutoff;
    private String reeferCutoff;
    private String siCutoff;
    private String vgmCutoff;
    private String transitDuration;
    private List<MarfretLeg> legs;
}
