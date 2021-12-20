package com.inttra.mercury.vas.model.hapaglloyd.routing;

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
    private ModeOfTransport exportMot;
    private ModeOfTransport importMot;
    private Haulage exportHaulage;
    private Haulage importHaulage;
    private Boolean onlyDirectRoutes = true;
    private Boolean isHazardous = true;
    private Boolean isReefer = true;
    private Boolean isOutOfGauge = true;
    private HapagLloydContractPartyIdentificator contractPartyIdentificator;
    private List<ContainerDetails> containerDetails;
}
