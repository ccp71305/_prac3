package com.inttra.mercury.vas.client.hapaglloyd;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.EXternalVesselVisibilityClient;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.InttraPartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.Set;

@Slf4j
public class HapaglloydVesselVisibilityServiceClient implements EXternalVesselVisibilityClient {

    @Override
    public Optional<InttraPartyResponse> processContractPartyRequest(String scac, String contractOrTariffNumber, InttraPrincipal actor) {
        return Optional.empty();
    }

    @Override
    public Optional<RoutingsResponse> processRoutingsRequest(RoutingsRequest request, InttraPrincipal actor) {
        return Optional.empty();
    }

    @Override
    public Set<String> getScacs() {
        return null;
    }
}
