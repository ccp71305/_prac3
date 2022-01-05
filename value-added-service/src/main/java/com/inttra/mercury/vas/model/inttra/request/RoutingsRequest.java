package com.inttra.mercury.vas.model.inttra.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.PartyIdentificator;
import com.inttra.mercury.vas.model.inttra.constants.MovementType;
import com.inttra.mercury.vas.model.inttra.constants.TransportMode;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Standard Request model for routing API request
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Standard Request model for routing API request")
public class RoutingsRequest {

    private String scacCode;

    private String origin;

    private String destination;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private String earliestDeparture;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private String latestArrival;

    private Integer timeRange;

    private TransportMode exportMot;

    private TransportMode importMot;

    private MovementType exportHaulage;

    private MovementType importHaulage;

    private Boolean onlyDirectRoutes;

    private Boolean isHazardous;

    private Boolean isReefer;

    private Boolean isOutOfGauge;

    private List<Container> containerDetails;

    private PartyIdentificator contractPartyIdentificator;
}
