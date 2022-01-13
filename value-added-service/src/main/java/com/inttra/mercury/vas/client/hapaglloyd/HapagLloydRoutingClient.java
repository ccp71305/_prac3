package com.inttra.mercury.vas.client.hapaglloyd;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.client.ExternalRoutingClient;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.dynamodb.RoutingDao;
import com.inttra.mercury.vas.mappers.hapaglloyd.HapagLloydToInttraRoutingResponseMapper;
import com.inttra.mercury.vas.mappers.hapaglloyd.InttraToHapagLloydRoutingRequestMapper;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLloydRoutingResponse;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLlyodRoutingRequest;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.validators.InttraRoutingRequestValidatorHapagLloyd;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Set;

import static javax.ws.rs.core.HttpHeaders.AUTHORIZATION;

@Slf4j

public class HapagLloydRoutingClient implements ExternalRoutingClient {

    private static final String SERVICE_KEY_NAME = "hapaglloydRoutings";
    private static final String TOKEN_TYPE_BEARER = "Bearer ";

    private final ExternalClient client;
    private final HapaglloydAuthClient authClient;
    private final RoutingDao routingDao;
    private final InttraRoutingRequestValidatorHapagLloyd hapagLloydValidator;
    private final InttraToHapagLloydRoutingRequestMapper requestMapper;
    private final HapagLloydToInttraRoutingResponseMapper responseMapper;
    private final ExternalServiceDefinition serviceDefinition;
    private final MultivaluedMap<String, Object> requestHeaders;

    @Inject
    public HapagLloydRoutingClient(ExternalClient client, HapaglloydAuthClient authClient,
                                   RoutingDao routingDao, InttraRoutingRequestValidatorHapagLloyd hapagLloydValidator,
                                   InttraToHapagLloydRoutingRequestMapper requestMapper, HapagLloydToInttraRoutingResponseMapper responseMapper, @Named(SERVICE_KEY_NAME) ExternalServiceDefinition serviceDefinition) {
        this.client = client;
        this.authClient = authClient;
        this.routingDao = routingDao;
        this.hapagLloydValidator = hapagLloydValidator;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.serviceDefinition = serviceDefinition;
        this.requestHeaders = SharedUtil.convertMapToMultivaluedMap(serviceDefinition.getHeaders());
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
                log.info("Response from Routing Request : "+new Gson().toJson(routingResponse));
                RoutingsResponse routingsResponse = responseMapper.mapResponse(routingResponse, response);
                routingDao.save(actor, routingRequest.getScacCode(), routingResponse, routingsResponse);
                return Optional.of(routingsResponse);
            } else {
                if (null != response) {
                    return Optional.of(populateErrorResponse(response));
                } else {
                    return Optional.empty();
                }
            }
        } catch (WebApplicationException wae) {
            if (null != wae.getResponse()) {
                RoutingsResponse response = populateErrorResponse(wae.getResponse());
                response.getError().setDetail(wae.getMessage());
                return Optional.of(response);
            } else {
                return Optional.empty();
            }

        }
        catch (JsonProcessingException e){
            log.error("Error in converting request to json",e);
            return Optional.empty();
        } finally {
            log.info("INTTRA to HapagLloyd Routing Request took {} ms",
                    ChronoUnit.MILLIS.between(startDateTime, LocalDateTime.now()));
        }
    }

    private RoutingsResponse populateErrorResponse(Response response) {
        RoutingsResponse routingsResponse = RoutingsResponse.builder().build();
        ErrorResponse errorResponse;
        try {
            errorResponse = response.readEntity(new GenericType<ErrorResponse>() {
            });
            log.info("Error response from Routing Request : "+new Gson().toJson(errorResponse));
        } catch (Exception e) {
            log.error("Error parsing error response from HL", e);
            errorResponse = ErrorResponse.builder().statusCode(response.getStatus()).build();
            errorResponse.setReasonPhrase(response.getStatusInfo().getReasonPhrase());
            errorResponse.setType(response.getStatusInfo().getFamily().name());
        }

        routingsResponse.setError(errorResponse);
        return routingsResponse;
    }

    @Override
    public Set<String> getScacs() {
        return serviceDefinition.getScacs();
    }

    private Response sendRequest(HapagLlyodRoutingRequest routingRequest) throws JsonProcessingException {
        String jsonRequest = new ObjectMapper().writeValueAsString(routingRequest);
        log.info("Routing Request Payload : "+jsonRequest);
        return client.makeApiCall(HttpMethod.POST,
                serviceDefinition.getUri(),
                serviceDefinition.getRetries(),
                getHeaders(),
                new MultivaluedHashMap<>(),
                (request) -> request.post(Entity.json(jsonRequest),
                        Response.class)
                /*(request) -> request.post(Entity.json(routingRequest),
                        Response.class)*/);
    }

    private MultivaluedMap<String, Object> getHeaders() {
        String token = TOKEN_TYPE_BEARER + authClient.getToken();
        MultivaluedMap<String, Object> headers = this.requestHeaders;
        headers.putSingle(AUTHORIZATION, token);
        return headers;
    }
}
