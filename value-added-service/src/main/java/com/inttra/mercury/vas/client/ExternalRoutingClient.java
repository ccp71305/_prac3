package com.inttra.mercury.vas.client;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.RoutingsDetails;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ExternalRoutingClient {

    /**
     * Process INTTRA's Contract Party Request submitted by INTTRA user
     * @param request Routing Request with model
     * @param actor INTTRA entity submitting request
     * @return INTTRA's Routing Response
     */
    Optional<RoutingsResponse> processRoutingsRequest(RoutingsRequest request, InttraPrincipal actor);

    /**
     * @return - Set of scac codes assigned to this client
     */
    Set<String> getScacs();
}
