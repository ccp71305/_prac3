package com.inttra.mercury.vas.model.hapaglloyd.routing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HapagLloydRoutingSection {

    private String standardLocode;
    private String standardLocationName;
    private String endLocationName;
    private String endLocode;
    private String modeOfTransport;
    private String departureDateTime;
    private String arrivalDateTime;
    private Integer voyageNumber;
    private String scheduleVoyageNumber;
    private String vesselName;
    private String motServiceCode;
    private Integer transitTime;
    private Boolean mainCarriage;
}
