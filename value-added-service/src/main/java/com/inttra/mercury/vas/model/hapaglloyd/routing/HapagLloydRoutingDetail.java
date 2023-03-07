package com.inttra.mercury.vas.model.hapaglloyd.routing;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class HapagLloydRoutingDetail {

    //as per ION-2757 - changed to startLocode
    @JsonProperty("startLocode")
    private String startLocationCode;
    //as per ION-2757 - incoming json property changes to startLocationName
    private String startLocationName;
    private String endLocationName;
    @JsonProperty("endLocode")
    private String endLocationCode;
    private String modeOfTransport;
    private String departureDateTime;
    private String arrivalDateTime;
    private Integer voyageNumber;
    private String scheduleVoyageNumber;
    private String vesselName;
    @JsonProperty("motServiceCode")
    private String service;
    private Integer transitTime;
    @JsonProperty("mainCarriage")
    private Boolean isMainCarriage;
}
