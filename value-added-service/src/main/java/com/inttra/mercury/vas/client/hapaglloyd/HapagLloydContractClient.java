package com.inttra.mercury.vas.client.hapaglloyd;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.vas.client.EXternalVesselVisibilityClient;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.model.hapaglloyd.contractparty.HapagLlyodContractPartyResponse;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.InttraPartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.validators.InttraContractPartyRequestValidatorHapagLloyd;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static javax.ws.rs.core.HttpHeaders.AUTHORIZATION;

@Slf4j
public class HapagLloydContractClient implements EXternalVesselVisibilityClient {

    private static final String SERVICE_KEY_NAME = "hapaglloydContract";
    private static final String TOKEN_TYPE_BEARER = "Bearer ";
    private static final String X_GLOBAL_TRANSACTION_ID = "X-Global-Transaction-ID";

    private final ExternalClient client;
    private final HapaglloydAuthClient authClient;
    private final ValueAddedServiceDao valueAddedServiceDao;
    private final InttraContractPartyRequestValidatorHapagLloyd hapagLloydValidator;
    private final ExternalServiceDefinition serviceDefinition;
    private final MultivaluedMap<String, Object> requestHeaders;

    @Inject
    public HapagLloydContractClient(ExternalClient client, HapaglloydAuthClient authClient,
                                    ValueAddedServiceDao valueAddedServiceDao,
                                    InttraContractPartyRequestValidatorHapagLloyd hapagLloydValidator,
                                    @Named(SERVICE_KEY_NAME) ExternalServiceDefinition serviceDefinition) {
        this.client = client;
        this.authClient = authClient;
        this.valueAddedServiceDao = valueAddedServiceDao;
        this.hapagLloydValidator = hapagLloydValidator;
        this.serviceDefinition = serviceDefinition;
        this.requestHeaders = SharedUtil.convertMapToMultivaluedMap(serviceDefinition.getHeaders());
        serviceDefinition.getHeaders().forEach((key, value) -> log.debug(key + ":" + value));
        ;
    }

    @Override
    public Optional<InttraPartyResponse> processContractPartyRequest(String scacCode, String contractOrTariffNumber,
                                                                     InttraPrincipal actor) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            hapagLloydValidator.validate(scacCode, contractOrTariffNumber, actor);
            Response response = sendRequest(contractOrTariffNumber);

            if (Response.Status.OK.getStatusCode() ==  response.getStatus()) {
                HapagLlyodContractPartyResponse partyResponse = response.readEntity(new GenericType<HapagLlyodContractPartyResponse>() {});
                partyResponse.setContractOrTariffNumber(contractOrTariffNumber);
                partyResponse.setCarrierUniqueResponseId(String.valueOf(response.getHeaders().getFirst(X_GLOBAL_TRANSACTION_ID)));
                partyResponse.setId(UUID.randomUUID().toString());
               //valueAddedServiceDao.save(actor, scacCode, partyResponse, partyResponse);
                return Optional.of(partyResponse);
            }
            else {
                String errorResponse = response.readEntity(new GenericType<String>(){});
                return Optional.empty();
            }


        } catch (WebApplicationException wae) {
            if (null != wae.getResponse().getEntity()) {
                ErrorResponse response = JsonSupport.fromJson(wae.getResponse().getEntity().toString(),
                        ErrorResponse.class);
                return Optional.of(InttraPartyResponse.builder().error(response).build());
            }
        } finally {
            log.debug("INTTRA to HapagLloyd Contract Party Determination took {} ms",
                    ChronoUnit.MILLIS.between(startDateTime, LocalDateTime.now()));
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

    private Response sendRequest(String contractNumber) {
        return client.makeApiCall(serviceDefinition.getMethod(),
                serviceDefinition.getUri() + contractNumber + "?third_party_id=INTTRA",
                serviceDefinition.getRetries(),
                getHeaders(),
                null,
                (request) -> request.get(Response.class));
    }

    private MultivaluedMap<String, Object> getHeaders() {
        String token = TOKEN_TYPE_BEARER  + authClient.getToken();
        MultivaluedMap<String, Object> headers = this.requestHeaders;
        headers.putSingle(AUTHORIZATION, token);
        log.info("Request Header Information : ");
        headers.entrySet().stream().forEach(e -> log.info("Name : {}, value : {}", e.getKey(), e.getValue()));
        return headers;
    }
}
