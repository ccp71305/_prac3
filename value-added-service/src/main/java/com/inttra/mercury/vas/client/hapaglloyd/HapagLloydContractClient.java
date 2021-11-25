package com.inttra.mercury.vas.client.hapaglloyd;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.ExternalValueAddedServiceClient;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;

import java.util.Set;

public class HapagLloydContractClient implements ExternalValueAddedServiceClient {
    @Override
    public ValueAddedServiceResponse process(ValueAddedServiceRequest inttraValueAddedServiceRequest, InttraPrincipal actor) {
        return null;
    }

    @Override
    public Set<String> getScacs() {
        return null;
    }
}
