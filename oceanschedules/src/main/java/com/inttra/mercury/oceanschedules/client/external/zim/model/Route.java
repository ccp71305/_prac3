package com.inttra.mercury.oceanschedules.client.external.zim.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Route {
    private Integer routeSequence;
    private String departurePort;
    private String departurePortName;
    private String departureDate;
    private String arrivalPort;
    private String arrivalPortName;
    private String arrivalDate;
    private Integer transitTime;
    private Integer routeLegCount;
    private List<RouteLeg> routeLegs;
}
