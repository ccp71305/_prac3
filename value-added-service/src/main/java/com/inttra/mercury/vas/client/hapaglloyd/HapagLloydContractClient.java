package com.inttra.mercury.vas.client.hapaglloyd;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.client.ExternalContractPartyClient;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.mappers.hapaglloyd.HapagLloydToInttraPartyResponseMapper;
import com.inttra.mercury.vas.model.hapaglloyd.contractparty.HapagLlyodContractPartyResponse;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.validators.InttraContractPartyRequestValidatorHapagLloyd;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static jakarta.ws.rs.core.HttpHeaders.AUTHORIZATION;

@Slf4j
public class HapagLloydContractClient implements ExternalContractPartyClient {

    public static final String CONTRACT_REQUEST = "contractRequest";
    public static final String CONTRACT_RESPONSE = "contractResponse";
    public static final String VAS_CONTRACT_DETERMINATION = "vas-contract-determination";
    private static final String SERVICE_KEY_NAME = "hapaglloydContract";
    private static final String TOKEN_TYPE_BEARER = "Bearer ";
    private final ExternalClient client;
    private final HapaglloydAuthClient authClient;
    private final InttraContractPartyRequestValidatorHapagLloyd hapagLloydValidator;
    private final HapagLloydToInttraPartyResponseMapper mapper;
    private final ExternalServiceDefinition serviceDefinition;
    private final MultivaluedMap<String, Object> requestHeaders;
    private final EventLogger eventLogger;

    @Inject
    public HapagLloydContractClient(ExternalClient client, HapaglloydAuthClient authClient,
                                    InttraContractPartyRequestValidatorHapagLloyd hapagLloydValidator,
                                    HapagLloydToInttraPartyResponseMapper mapper,
                                    @Named(SERVICE_KEY_NAME) ExternalServiceDefinition serviceDefinition,
                                    EventLogger eventLogger) {
        this.client = client;
        this.authClient = authClient;
        this.hapagLloydValidator = hapagLloydValidator;
        this.mapper = mapper;
        this.serviceDefinition = serviceDefinition;
        this.requestHeaders = SharedUtil.convertMapToMultivaluedMap(serviceDefinition.getHeaders());
        this.eventLogger = eventLogger;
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
                Map<String, String> tokens = new HashMap<>();
                tokens.put(CONTRACT_REQUEST, contractOrTariffNumber);
                tokens.put(CONTRACT_RESPONSE, JsonSupport.toJson(partyResponse));
                MetaData metaData = getMetaData(partyResponse.getId());
                eventLogger.logCloseRunEvent(metaData, null, partyResponse.getId(), null, VAS_CONTRACT_DETERMINATION, LocalDateTime.now(), true,
                        tokens);

                return Optional.of(partyResponse);
            } else {
                if (null != response) {
                    return Optional.of(populateErrorResponse(response, contractOrTariffNumber));
                } else {
                    return Optional.empty();
                }
            }
        } catch (WebApplicationException | ExecutionException wae) {
            if ( wae instanceof  WebApplicationException && null != ((WebApplicationException)wae).getResponse()) {
                return Optional.of(populateErrorResponse(((WebApplicationException)wae).getResponse(), contractOrTariffNumber));
            } else {
                return Optional.empty();
            }
        } finally {
            log.debug("INTTRA to HapagLloyd Contract Party Determination took {} ms",
                    ChronoUnit.MILLIS.between(startDateTime, LocalDateTime.now()));
        }
    }

    private MetaData getMetaData(String workflowId) {
        return new MetaData.Builder(workflowId, workflowId, workflowId, null, null, VAS_CONTRACT_DETERMINATION,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setMessageId(workflowId)
                .setProjections(new HashMap<>())
                .build();
    }

    private PartyResponse populateErrorResponse(Response response, String contractOrTariffNumber) {
        PartyResponse partyResponse = PartyResponse.builder().id(UUID.randomUUID().toString()).build();
        ErrorResponse errorResponse;
        try {
            errorResponse = response.readEntity(new GenericType<ErrorResponse>() {});
        } catch (Exception e) {
            log.error("Error parsing error response from HL", e);
            errorResponse = ErrorResponse.builder().statusCode(response.getStatus()).build();
            errorResponse.setReasonPhrase(response.getStatusInfo().getReasonPhrase());
            errorResponse.setType(response.getStatusInfo().getFamily().name());
            errorResponse.setGlobalTransactionId(response.getHeaderString("X-Global-Transaction-ID"));
        }

        partyResponse.setError(errorResponse);
        log.info("Contract Error Response: " + JsonSupport.toJson(partyResponse));
        Map<String, String> tokens = new HashMap<>();
        tokens.put(CONTRACT_REQUEST, contractOrTariffNumber);
        tokens.put(CONTRACT_RESPONSE, JsonSupport.toJson(partyResponse));
        MetaData metaData = getMetaData(partyResponse.getId());
        eventLogger.logCloseRunEvent(metaData, null, partyResponse.getId(), null, VAS_CONTRACT_DETERMINATION, LocalDateTime.now(),
                false,
                tokens);
        return partyResponse;
    }

    @Override
    public Set<String> getScacs() {
        return serviceDefinition.getScacs();
    }

    private Response sendRequest(String contractNumber) throws ExecutionException {
        return client.makeApiCall(serviceDefinition.getMethod(),
                serviceDefinition.getUri() + contractNumber + "?third_party_id=INTTRA",
                serviceDefinition.getRetries(),
                getHeaders(),
                new MultivaluedHashMap<>(),
                (request) -> request.get(Response.class));
    }

    private MultivaluedMap<String, Object> getHeaders() throws ExecutionException {
        String token = TOKEN_TYPE_BEARER + authClient.getToken();
        MultivaluedMap<String, Object> headers = this.requestHeaders;
        headers.putSingle(AUTHORIZATION, token);
        return headers;
    }
}
