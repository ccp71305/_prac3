package com.inttra.mercury.vas.client.hapaglloyd;

import com.google.gson.Gson;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.client.ExternalContractPartyClient;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.common.logging.EventLogHandler;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.dynamodb.ContractDao;
import com.inttra.mercury.vas.mappers.hapaglloyd.HapagLloydToInttraPartyResponseMapper;
import com.inttra.mercury.vas.model.hapaglloyd.contractparty.HapagLlyodContractPartyResponse;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.validators.InttraContractPartyRequestValidatorHapagLloyd;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static javax.ws.rs.core.HttpHeaders.AUTHORIZATION;

@Slf4j
public class HapagLloydContractClient implements ExternalContractPartyClient {

    private static final String SERVICE_KEY_NAME = "hapaglloydContract";
    private static final String TOKEN_TYPE_BEARER = "Bearer ";

    private final ExternalClient client;
    private final HapaglloydAuthClient authClient;
    private final ContractDao contractDao;
    private final InttraContractPartyRequestValidatorHapagLloyd hapagLloydValidator;
    private final HapagLloydToInttraPartyResponseMapper mapper;
    private final ExternalServiceDefinition serviceDefinition;
    private final MultivaluedMap<String, Object> requestHeaders;
   // private final EventLogHandler logHandler;

    @Inject
    public HapagLloydContractClient(ExternalClient client, HapaglloydAuthClient authClient,
                                    ContractDao contractDao,
                                    InttraContractPartyRequestValidatorHapagLloyd hapagLloydValidator,
                                    HapagLloydToInttraPartyResponseMapper mapper, @Named(SERVICE_KEY_NAME) ExternalServiceDefinition serviceDefinition/*, EventLogHandler logHandler*/) {
        this.client = client;
        this.authClient = authClient;
        this.contractDao = contractDao;
        this.hapagLloydValidator = hapagLloydValidator;
        this.mapper = mapper;
        this.serviceDefinition = serviceDefinition;
        this.requestHeaders = SharedUtil.convertMapToMultivaluedMap(serviceDefinition.getHeaders());
        //this.logHandler = logHandler;
        serviceDefinition.getHeaders().forEach((key, value) -> log.debug(key + ":" + value));
    }

    @Override
    public Optional<PartyResponse> processContractPartyRequest(String scacCode, String contractOrTariffNumber,
                                                               InttraPrincipal actor) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            hapagLloydValidator.validate(scacCode, contractOrTariffNumber, actor);
            Response response = sendRequest(contractOrTariffNumber);

            if (response != null && Response.Status.OK.getStatusCode() == response.getStatus()) {

                PartyResponse partyResponse =
                        mapper.mapResponse(response.readEntity(new GenericType<HapagLlyodContractPartyResponse>() {
                        }), response, contractOrTariffNumber);
                log.info("Contract party response : "+ new Gson().toJson(partyResponse));
                /*contractDao.save(actor, scacCode, null, partyResponse);
                String workflowId= UUID.randomUUID().toString();
                MetaData updatedMetaData = new MetaData.Builder(
                        workflowId,
                        workflowId,
                        workflowId,
                        null,
                        null,
                        "vas",
                        LocalDateTime.now(Clock.systemUTC()))
                        .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                        .setMessageId(workflowId)
                        .setProjections(new HashMap<>())
                        .build();
                logHandler.logEvent(updatedMetaData, Entity.json(partyResponse).toString(),"vas",true,
                        new HashMap<>(),null);*/
                return Optional.of(partyResponse);
            } else {
                if (null != response) {
                    return Optional.of(populateErrorResponse(response));
                } else {
                    return Optional.empty();
                }
            }
        } catch (WebApplicationException wae) {
            if (null != wae.getResponse()) {
                return Optional.of(populateErrorResponse(wae.getResponse()));
            } else {
                return Optional.empty();
            }
        } finally {
            log.debug("INTTRA to HapagLloyd Contract Party Determination took {} ms",
                    ChronoUnit.MILLIS.between(startDateTime, LocalDateTime.now()));
        }
    }

    private PartyResponse populateErrorResponse(Response response) {
        PartyResponse partyResponse = PartyResponse.builder().build();
        ErrorResponse errorResponse;
        try {
            errorResponse = response.readEntity(new GenericType<ErrorResponse>() {
            });
        } catch (Exception e) {
            log.error("Error parsing error response from HL", e);
            errorResponse = ErrorResponse.builder().statusCode(response.getStatus()).build();
            errorResponse.setReasonPhrase(response.getStatusInfo().getReasonPhrase());
            errorResponse.setType(response.getStatusInfo().getFamily().name());
        }

        partyResponse.setError(errorResponse);
        return partyResponse;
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
                new MultivaluedHashMap<>(),
                (request) -> request.get(Response.class));
    }

    private MultivaluedMap<String, Object> getHeaders() {
        String token = TOKEN_TYPE_BEARER + authClient.getToken();
        MultivaluedMap<String, Object> headers = this.requestHeaders;
        headers.putSingle(AUTHORIZATION, token);
        return headers;
    }
}
