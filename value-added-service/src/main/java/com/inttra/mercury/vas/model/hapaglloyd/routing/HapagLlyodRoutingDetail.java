package com.inttra.mercury.vas.model.hapaglloyd.routing;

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
    private String startLocationCode;
    private String endLocationName;
    private String endLocationCode;
    private String nameOfVesselOnMainCarriage;
    private String scheduledVoyageNumberOnMainCarriage;
    private String serviceOnMainCarriage;
    private String departureDateTime;
    private String arrivaleDateTime;
    private Integer transitTime;
    private Integer numberOfTransshipments;
    private VesselSpaceAvailabilityStatus availabilityStatus;
    private Boolean displayRestriction;
    private List<HapagLloydRoutingDetail> details;
    private List<HapagLlyodRoutingRestrictionReason> restrictionReason;
}
