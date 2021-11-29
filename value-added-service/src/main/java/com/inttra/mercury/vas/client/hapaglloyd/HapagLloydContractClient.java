package com.inttra.mercury.vas.client.hapaglloyd;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.EXternalVesselVisibilityClient;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.validators.InttraContractPartyRequestValidatorHapagLloyd;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static javax.ws.rs.core.HttpHeaders.AUTHORIZATION;

public class HapagLloydContractClient implements EXternalVesselVisibilityClient {

    private final ExternalClient client;
    private final HapaglloydAuthClient authClient;
    private final ValueAddedServiceDao valueAddedServiceDao;
    private final InttraContractPartyRequestValidatorHapagLloyd hapagLloydValidator;
    private final ExternalServiceDefinition serviceDefinition;
    private final MultivaluedMap<String, Object> requestHeaders;

    @Inject
    public HapagLloydContractClient(ExternalClient client, HapaglloydAuthClient authClient, ValueAddedServiceDao valueAddedServiceDao, InttraContractPartyRequestValidatorHapagLloyd hapagLloydValidator, ExternalServiceDefinition serviceDefinition, MultivaluedMap<String, Object> requestHeaders) {
        this.client = client;
        this.authClient = authClient;
        this.valueAddedServiceDao = valueAddedServiceDao;
        this.hapagLloydValidator = hapagLloydValidator;
        this.serviceDefinition = serviceDefinition;
        this.requestHeaders = requestHeaders;
    }

    @Override
    public Optional<PartyResponse> processContractPartyRequest(String scacCode, String contractOrTariffNumber, InttraPrincipal actor) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try{
            hapagLloydValidator.validate(scacCode,contractOrTariffNumber,actor);
        }catch (Exception e)
        {

        }
        return Optional.empty();
    }

    @Override
    public Optional<RoutingsResponse> processRoutingsRequest(RoutingsRequest request, InttraPrincipal actor) {
        return Optional.empty();
    }

    @Override
    public Set<String> getScacs() {
        return serviceDefinition.getScacs();
    }

    private Response sendRequest(HapaglloydVesselVisibilityServiceClient hapagLloydValueAddedServiceRequest) {
        return client.makeApiCall(serviceDefinition.getMethod(),
                serviceDefinition.getUri(),
                serviceDefinition.getRetries(),
                getHeaders(),
                null,
                (request) -> request.post(Entity.json(hapagLloydValueAddedServiceRequest),
                        Response.class));
    }

    private MultivaluedMap<String, Object> getHeaders() {
        String token = TOKEN_TYPE_BEARER + " " + authClient.getToken();
        MultivaluedMap<String, Object> headers = this.requestHeaders;
        headers.putSingle(AUTHORIZATION, token);
        return headers;
    }
}
