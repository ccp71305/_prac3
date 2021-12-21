package com.inttra.mercury.vas.model.hapaglloyd.routing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HapagLloydRoutingDetail {

    private String startLocationCode;
    private String startLocationName;
    private String endLocationName;
    private String endLocationCode;
    private String modeOfTransport;
    private String departureDateTime;
    private String arrivalDateTime;
    private Integer voyageNumber;
    private String scheduledVoyageNumber;
    private String vesselName;
    private String service;
    private Integer transitTime;
    private Boolean isMainCarriage;
}
