package com.inttra.mercury.vas.client;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;

import java.util.Optional;
import java.util.Set;

/**
 * Interface for processing Real Time Vessel Visibility  Contract Party Requests
 */
public interface ExternalContractPartyClient {

    /**
     * Process INTTRA's Contract Party Request submitted by INTTRA user
     * @param scac Carrier Scac for the booking
     * @param contractOrTariffNumber contract or tariff number from the booking
     * @param actor INTTRA entity submitting request
     * @return INTTRA's Contract Party Response
     */
    Optional<PartyResponse> processContractPartyRequest(String scac, String contractOrTariffNumber, InttraPrincipal actor);

    /**
     * @return - Set of scac codes assigned to this client
     */
    Set<String> getScacs();
}
