package com.inttra.mercury.oceanschedules.collector.client.external.maersk.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransportSchedule {
    private String departureDateTime;
    private String arrivalDateTime;
    private Vessel firstDepartureVessel;
    private String transitTime;
    private ScheduleFacilities facilities;
    private List<TransportLeg> transportLegs;
}
