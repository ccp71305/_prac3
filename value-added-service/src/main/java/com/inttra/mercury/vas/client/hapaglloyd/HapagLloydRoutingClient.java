package com.inttra.mercury.vas.client.hapaglloyd;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.client.ExternalRoutingClient;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.mappers.hapaglloyd.HapagLloydToInttraRoutingResponseMapper;
import com.inttra.mercury.vas.mappers.hapaglloyd.InttraToHapagLloydRoutingRequestMapper;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLloydRoutingResponse;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLlyodRoutingRequest;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.validators.InttraRoutingRequestValidatorHapagLloyd;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static jakarta.ws.rs.core.HttpHeaders.AUTHORIZATION;

@Slf4j

public class HapagLloydRoutingClient implements ExternalRoutingClient {

    public static final String ROUTING_RESPONSE = "routingResponse";
    public static final String ROUTING_REQUEST = "routingRequest";
    public static final String VAS_ROUTING_REQUEST = "vas-routing-request";
    private static final String SERVICE_KEY_NAME = "hapaglloydRoutings";
    private static final String TOKEN_TYPE_BEARER = "Bearer ";
    private final ExternalClient client;
    private final HapaglloydAuthClient authClient;
    private final InttraRoutingRequestValidatorHapagLloyd hapagLloydValidator;
    private final InttraToHapagLloydRoutingRequestMapper requestMapper;
    private final HapagLloydToInttraRoutingResponseMapper responseMapper;
    private final ExternalServiceDefinition serviceDefinition;
    private final MultivaluedMap<String, Object> requestHeaders;
    private final EventLogger eventLogger;

    @Inject
    public HapagLloydRoutingClient(ExternalClient client, HapaglloydAuthClient authClient,
                                   InttraRoutingRequestValidatorHapagLloyd hapagLloydValidator,
                                   InttraToHapagLloydRoutingRequestMapper requestMapper, HapagLloydToInttraRoutingResponseMapper responseMapper, @Named(SERVICE_KEY_NAME) ExternalServiceDefinition serviceDefinition, EventLogger eventLogger) {
        this.client = client;
        this.authClient = authClient;
        this.hapagLloydValidator = hapagLloydValidator;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.serviceDefinition = serviceDefinition;
        this.requestHeaders = SharedUtil.convertMapToMultivaluedMap(serviceDefinition.getHeaders());
        this.eventLogger = eventLogger;
        serviceDefinition.getHeaders().forEach((key, value) -> log.debug(key + ":" + value));
    }

    @Override
    public Optional<RoutingsResponse> processRoutingsRequest(RoutingsRequest routingRequest,
                                                             InttraPrincipal actor) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            hapagLloydValidator.validate(routingRequest, actor);
            HapagLlyodRoutingRequest request = requestMapper.mapRequest(routingRequest, actor);
            Response response = sendRequest(request);

            if (null != response && Response.Status.OK.getStatusCode() == response.getStatus()) {
                HapagLloydRoutingResponse routingResponse = response.readEntity(new GenericType<HapagLloydRoutingResponse>() {
                });
                RoutingsResponse routingsResponse = responseMapper.mapResponse(routingResponse, response);
                Collections.sort(routingsResponse.getRoutings());
                Map<String, String> tokens = new HashMap<>();
                tokens.put(ROUTING_REQUEST, JsonSupport.toJson(routingRequest));
                tokens.put(ROUTING_RESPONSE, JsonSupport.toJson(routingsResponse));
                MetaData metaData = getMetaData(routingsResponse.getId());
                eventLogger.logCloseRunEvent(metaData, null, routingsResponse.getId(), null, VAS_ROUTING_REQUEST, LocalDateTime.now(), true,
                        tokens);
                return Optional.of(routingsResponse);

            } else {
                if (null != response) {
                    return Optional.of(populateErrorResponse(response, routingRequest));
                } else {
                    return Optional.empty();
                }
            }
        } catch (WebApplicationException wae) {
            log.error("WebApplicationException occurred during Routing Request", wae);
            if (null != wae.getResponse()) {
                RoutingsResponse response = populateErrorResponse(wae.getResponse(), routingRequest);
                response.getError().setDetail(wae.getMessage());
                return Optional.of(response);
            } else {
                return Optional.empty();
            }

        } catch (JsonProcessingException e) {
            log.error("Error in converting request to json", e);
            return Optional.empty();
        } catch (ExecutionException e) {
            log.error("Error getting Auth Token", e);
            return Optional.empty();
        } finally {
            log.info("INTTRA to HapagLloyd Routing Request took {} ms",
                    ChronoUnit.MILLIS.between(startDateTime, LocalDateTime.now()));
        }
    }

    private RoutingsResponse populateErrorResponse(Response response, RoutingsRequest routingRequest) {
        RoutingsResponse routingsResponse = RoutingsResponse.builder().id(UUID.randomUUID().toString()).build();
        ErrorResponse errorResponse;
        try {
            errorResponse = response.readEntity(new GenericType<ErrorResponse>() {});
            log.info("Error response from Routing Request : " + JsonSupport.toJson(errorResponse));
        } catch (Exception e) {
            log.error("Error parsing error response from HL", e);
            errorResponse = ErrorResponse.builder().statusCode(response.getStatus()).build();
            errorResponse.setReasonPhrase(response.getStatusInfo().getReasonPhrase());
            errorResponse.setType(response.getStatusInfo().getFamily().name());
            errorResponse.setGlobalTransactionId(response.getHeaderString("X-Global-Transaction-ID"));
        }

        routingsResponse.setError(errorResponse);
        log.info("Routing Error response : " + JsonSupport.toJson(errorResponse));
        Map<String, String> tokens = new HashMap<>();
        tokens.put(ROUTING_REQUEST, JsonSupport.toJson(routingRequest));
        tokens.put(ROUTING_RESPONSE, JsonSupport.toJson(routingsResponse));
        MetaData metaData = getMetaData(routingsResponse.getId());
        eventLogger.logCloseRunEvent(metaData, null, routingsResponse.getId(), null, VAS_ROUTING_REQUEST,
                LocalDateTime.now(), false, tokens);
        return routingsResponse;
    }

    @Override
    public Set<String> getScacs() {
        return serviceDefinition.getScacs();
    }

    private Response sendRequest(HapagLlyodRoutingRequest routingRequest) throws JsonProcessingException, ExecutionException {
        String jsonRequest = JsonSupport.toJson(routingRequest);
        log.info("Routing Request Payload : " + jsonRequest);
        return client.makeApiCall(HttpMethod.POST,
                serviceDefinition.getUri(),
                serviceDefinition.getRetries(),
                getHeaders(),
                new MultivaluedHashMap<>(),
                (request) -> request.post(Entity.json(jsonRequest),
                        Response.class));
    }

    private MultivaluedMap<String, Object> getHeaders() throws ExecutionException {
        String token = TOKEN_TYPE_BEARER + authClient.getToken();
        MultivaluedMap<String, Object> headers = this.requestHeaders;
        headers.putSingle(AUTHORIZATION, token);
        return headers;
    }

    private MetaData getMetaData(String workflowId) {
        return new MetaData.Builder(workflowId, workflowId, workflowId, null, null, VAS_ROUTING_REQUEST,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setMessageId(workflowId)
                .setProjections(new HashMap<>())
                .build();
    }
}
