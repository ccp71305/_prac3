package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/*
 * This class represents an ANSI (X12) implmentation of a schedule (323 message)
 */
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AnsiSchedule implements Serializable {
    private String interchangeTimestamp;
    private String actionType;
    private String scacCode;
    private String conveyanceReferenceNumber;
    private String vesselOwner;
    private String lloydsNumber;
    private String vesselName;
    private String vesselCountryOfOrigin;
    private String voyageNumber;
    private String alternateVoyageNumber;
    private String serviceName;
    private List<AnsiPort> ports;
    private Boolean allowsRORO;
    private Boolean allowsBreakbulk;

}
