package com.inttra.mercury.oceanschedules.client.external.sealead.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Results {
    @JsonProperty("__metadata")
    private Metadata metadata;
    @JsonProperty("ScheduleId")
    private String scheduleId;
    @JsonProperty("Bkcutoff")
    private String bkCutoff;
    @JsonProperty("Carriername")
    private String carrierName;
    @JsonProperty("Destinationarrivaldate")
    private String destinationArrivalDate;
    @JsonProperty("Destinationcityname")
    private String destinationCityName;
    @JsonProperty("Destinationcountry")
    private String destinationCountry;
    @JsonProperty("Destinationsubdivision")
    private String destinationSubdivision;
    @JsonProperty("Destinationterminal")
    private String destinationTerminal;
    @JsonProperty("Destinationunloc")
    private String destinationunloc;
    @JsonProperty("Estimatedterminalcutoff")
    private String estimatedTerminalCutoff;
    @JsonProperty("Hazbkcutoff")
    private String hazbkCutoff;
    @JsonProperty("Imonumber")
    private String imoNumber;
    @JsonProperty("Origincityname")
    private String originCityName;
    @JsonProperty("Origincountry")
    private String originCountry;
    @JsonProperty("Origindeparturedate")
    private String originDepartureDate;
    @JsonProperty("Originsubdivision")
    private String originSubdivision;
    @JsonProperty("Originterminal")
    private String originTerminal;
    @JsonProperty("Originunloc")
    private String originunloc;
    @JsonProperty("Reefercutoff")
    private String reeferCutoff;
    @JsonProperty("Scac")
    private String scac;
    @JsonProperty("Scheduletype")
    private String scheduleType;
    @JsonProperty("Servicename")
    private String serviceName;
    @JsonProperty("Sicutoff")
    private String siCutoff;
    @JsonProperty("Terminalcutoff")
    private String terminalCutoff;
    @JsonProperty("Totalduration")
    private String totalDuration;
    @JsonProperty("Vesselname")
    private String vesselName;
    @JsonProperty("Vgmcutoff")
    private String vgmCutoff;
    @JsonProperty("Voyagenumber")
    private String voyageNumber;
    @JsonProperty("ActionIndicator")
    private String actionIndicator;
    @JsonProperty("Zkey")
    private String zKey;
    @JsonProperty("ScheduleToLeg")
    private ScheduleToLeg scheduleToLeg;
}
