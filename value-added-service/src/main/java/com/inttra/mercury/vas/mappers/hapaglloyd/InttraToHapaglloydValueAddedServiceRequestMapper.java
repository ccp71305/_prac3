package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.google.inject.Inject;
import com.inttra.mercury.vas.mappers.InttraToCarrierValueAddedServiceRequestMapper;
import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.networkservices.participant.NetworkParticipantClient;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.time.LocalTime;

@Slf4j
public class InttraToHapaglloydValueAddedServiceRequestMapper implements InttraToCarrierValueAddedServiceRequestMapper<HapagLloydValueAddedServiceRequest> {
    private final static LocalTime LOCAL_START_OF_DAY = LocalTime.of(0, 0, 0,0);
    private final NetworkParticipantClient networkParticipantClient;

    @Inject
    public InttraToHapaglloydValueAddedServiceRequestMapper(NetworkParticipantClient networkParticipantClient) {
        this.networkParticipantClient = networkParticipantClient;
    }

    /**
     * Maps INTTRA's Value Added Service Request to CMA's Value Added Service Request request
     * @param inttraValueAddedServiceRequest Validated INTTRA VAS request
     * @return CMA VAS Request
     */
    @Override
    public HapagLloydValueAddedServiceRequest mapRequest(ValueAddedServiceRequest inttraValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest == null) {
            throw new WebApplicationException("Request cannot be null", Response.Status.BAD_REQUEST);
            //setCompany()
            //setPartyFunctions
            //setrateAgreementNumber
            //setRoutingOfShipment
            //ContainerGroup
        }
        HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest = new HapagLloydValueAddedServiceRequest();

        return hapagLloydValueAddedServiceRequest;
    }


}
