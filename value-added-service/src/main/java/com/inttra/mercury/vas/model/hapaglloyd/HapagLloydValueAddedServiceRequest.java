package com.inttra.mercury.vas.model.hapaglloyd;

import com.inttra.mercury.vas.model.hapaglloyd.constants.Language;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(description = "Structured request for value added services.")
public class HapagLloydValueAddedServiceRequest {
    private Integer customer;

    private PartyFunctions partyFunctions;

    private String rateAgreementNumber;

    private Language language = Language.ENGLISH;

    private RoutingOfShipment routingOfShipment;

    private List<ContainerGroup> containerGroups;

}

