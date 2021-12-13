package com.inttra.mercury.vas.model.inttra;

import com.inttra.mercury.vas.model.inttra.constants.TransportMode;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * This represents Schedule Details sent by a carrier
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "This represents Schedule Details sent by a carrier")
public class ScheduleDetails {

    private Date arrivalDateTime;

    private Date departureDateTime;

    private String startLocationName;

    private String startLocationCode;

    private String endLocationName;

    private String endLocationCode;

    private TransportMode modeOfTransport;

    private Integer voyageNumber;

    private String scheduledVoyageNumber;

    private String vesselName;

    private String service;

    private String transitTime;

    private Boolean isMainCarriage;
}
