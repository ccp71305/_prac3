package com.inttra.mercury.oceanschedules.client.external.zim.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class RouteLeg {
    private Integer legOrder;
    private String departurePortName;
    private String departurePort;
    private String departureDate;
    private String arrivalPortName;
    private String arrivalPort;
    private String arrivalDate;
    private String line;
    private String vesselName;
    private String vesselCode;
    private String lloydsCode;
    private String callSign;
    private String voyage;
    private String leg;
    private String consortSailingNumber;
    private String depotFrom;
    private String depotTo;
    private String docClosingDate;
    private String vgmClosingDate;
    private String firstGateInDate;
    private String containerClosingDate;
    private String hazardousDocsCutOff;
    private String amsClosingDate;
    private String reeferEntryPortCutOffDate;
    private String usDocClosingDate;
}
