package com.inttra.mercury.vas.model.hapaglloyd.routing;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.vas.model.inttra.constants.VesselSpaceAvailabilityStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HapagLlyodRoutingDetail {

    private HapagLloydRoutingId routingId;
    private String startLocationName;
    @JsonProperty("startLocode")
    private String startLocationCode;
    private String endLocationName;
    @JsonProperty("endLocode")
    private String endLocationCode;
    private String nameOfVesselOnMainCarriage;
    private String scheduleVoyageNumberOnMainCarriage;
    private String serviceOnMainCarriage;
    private String departureDateTime;
    private String arrivalDateTime;
    private Integer transitTime;
    private Integer numberOfTransshipments;
    private VesselSpaceAvailabilityStatus availabilityStatus;
    private Boolean displayRestriction;
    @JsonProperty("routingSections")
    private List<HapagLloydRoutingDetail> details;
    private List<HapagLlyodRoutingRestrictionReason> restrictionReasons;
}
