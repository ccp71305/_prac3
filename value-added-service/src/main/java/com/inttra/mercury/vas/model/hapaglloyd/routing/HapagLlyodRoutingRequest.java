package com.inttra.mercury.vas.model.hapaglloyd.routing;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.vas.model.hapaglloyd.ContainerDetails;
import com.inttra.mercury.vas.model.hapaglloyd.constants.Haulage;
import com.inttra.mercury.vas.model.hapaglloyd.constants.ModeOfTransport;
import com.inttra.mercury.vas.model.hapaglloyd.contractparty.HapagLloydContractPartyIdentificator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HapagLlyodRoutingRequest {

    private String origin;
    private String destination;
    private String earliestDeparture;
    private String latestArrival;
    private Integer timeRange;
    private String exportMot;
    private String importMot;
    private String exportHaulage;
    private String importHaulage;
    private Boolean onlyDirectRoutes = true;
    private Boolean isHazardous = true;
    private Boolean isReefer = true;
    private Boolean isOutOfGauge = true;
    @JsonProperty("contractPartyIdentificator")
    private HapagLloydContractPartyIdentificator contractPartyIdentifier;
    private List<ContainerDetails> containerDetails;
}
