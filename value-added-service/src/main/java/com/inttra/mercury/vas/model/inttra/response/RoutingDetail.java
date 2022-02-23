package com.inttra.mercury.vas.model.inttra.response;

import com.inttra.mercury.vas.model.inttra.RestrictionReason;
import com.inttra.mercury.vas.model.inttra.RoutingId;
import com.inttra.mercury.vas.model.inttra.ScheduleDetail;
import com.inttra.mercury.vas.model.inttra.constants.VesselSpaceAvailabilityStatus;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * This represents response to routing request sent by a carrier
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "This represents response to routing request sent by a carrier")
public class RoutingDetail implements Comparable<RoutingDetail> {

    private RoutingId routingId;

    private String startLocationCode;

    private String startLocationName;

    private String endLocationCode;

    private String endLocationName;

    private String nameOfVesselOnMainCarriage;

    private String scheduledVoyageNumberOnMainCarriage;

    private String serviceOnMainCarriage;

    private Date arrivalDateTime;

    private Date departureDateTime;

    private Integer transitTime;

    private Integer numberOfTransshipments;

    private List<ScheduleDetail> details;

    private VesselSpaceAvailabilityStatus availablityStatus;

    private Boolean displayRestriction;

    private List<RestrictionReason> restrictionReasons;

    @Override
    public int compareTo(RoutingDetail other) {
        return this.getDepartureDateTime().compareTo(other.getDepartureDateTime());
    }
}
