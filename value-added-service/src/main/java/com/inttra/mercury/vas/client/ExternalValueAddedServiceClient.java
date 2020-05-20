package com.inttra.mercury.vas.client;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;

import java.util.Set;

/**
 * Interface for processing VAS requests
 */
public interface ExternalValueAddedServiceClient {
    /**
     * Process INTTRA's VAS request submitted by INTTRA user
     * @param inttraValueAddedServiceRequest INTTRA VAS Request
     * @param actor INTTRA entity submitting request
     * @return INTTRA's VAS response
     */
    ValueAddedServiceResponse process(ValueAddedServiceRequest inttraValueAddedServiceRequest, InttraPrincipal actor);

    /**
     * @return - Set of scac codes assigned to this client
     */
    Set<String> getScacs();
}
