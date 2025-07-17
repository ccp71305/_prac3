package com.inttra.mercury.oceanschedules.process.common.model.external.zim;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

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
