package com.inttra.mercury.oceanschedules.process.inbound.models.ansi;

import java.io.Serializable;
import java.util.List;

/*
 * This class represents an ANSI (X12) implmentation of a schedule (323 message)
 */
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

}
