package com.inttra.mercury.vas.model.inttra.request;

import com.inttra.mercury.vas.model.hapaglloyd.constants.ModeOfTransport;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.constants.TransportMode;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 *  Standard Request model for routing API request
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

    private Date earliestDeparture;

    private Date latestArrival;

    private Integer timeRange;

    private ModeOfTransport exportMot;

    private ModeOfTransport importMot;

    private TransportMode exportHaulage;

    private TransportMode importHaulage;

    private Boolean onlyDirectRoutes;

    private Boolean isHazardous;

    private Boolean isReefer;

    private Boolean isOutOfGauge;

    private List<Container> containerDetails;

    private String contractPartyIdentificator;
}
