package com.inttra.mercury.vas.model.inttra.response;

import com.inttra.mercury.vas.model.inttra.RestrictReason;
import com.inttra.mercury.vas.model.inttra.ScheduleDetails;
import com.inttra.mercury.vas.model.inttra.constants.RestrictionCode;
import com.inttra.mercury.vas.model.inttra.constants.VesselSpaceAvailabilityStatus;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 *  This represents response to routing request sent by a carrier
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "This represents response to routing request sent by a carrier")
public class RoutingsResponse {

    private String routingId;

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

    private List<ScheduleDetails> details;

    private VesselSpaceAvailabilityStatus availabilityStatus;

    private Boolean displayRestriction;

    private List<RestrictReason> restrictionReason;

    private ErrorResponse error;
}
