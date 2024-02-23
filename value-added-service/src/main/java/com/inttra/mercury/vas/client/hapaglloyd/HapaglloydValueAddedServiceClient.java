package com.inttra.mercury.vas.client.hapaglloyd;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.client.ExternalValueAddedServiceClient;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.mappers.hapaglloyd.HapaglloydToInttraValuesAddedServiceResponseMapper;
import com.inttra.mercury.vas.mappers.hapaglloyd.InttraToHapaglloydValueAddedServiceRequestMapper;
import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedService;
import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForHapaglloyd;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;

import static jakarta.ws.rs.core.HttpHeaders.AUTHORIZATION;

@Slf4j
public class HapaglloydValueAddedServiceClient implements ExternalValueAddedServiceClient {

    private final MultivaluedMap<String, Object> requestHeaders;
    private final ExternalServiceDefinition serviceDefinition;
    private final InttraToHapaglloydValueAddedServiceRequestMapper requestMapper;
    private final HapaglloydToInttraValuesAddedServiceResponseMapper responseMapper;
    private final InttraValueAddedServiceRequestValidatorForHapaglloyd inttraValueAddedServiceRequestValidator;
    private final ExternalClient client;
    private final HapaglloydAuthClient authClient;
    private final ValueAddedServiceDao valueAddedServiceDao;

    @Inject
    public HapaglloydValueAddedServiceClient(@Named(SERVICE_KEY_NAME) ExternalServiceDefinition serviceDefinition,
                                             ExternalClient client,
                                             InttraToHapaglloydValueAddedServiceRequestMapper requestMapper,
                                             HapaglloydToInttraValuesAddedServiceResponseMapper responseMapper,
                                             InttraValueAddedServiceRequestValidatorForHapaglloyd inttraValueAddedServiceRequestValidator,
                                             HapaglloydAuthClient authClient,
                                             ValueAddedServiceDao valueAddedServiceDao) {
        this.serviceDefinition = serviceDefinition;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.inttraValueAddedServiceRequestValidator = inttraValueAddedServiceRequestValidator;
        this.client = client;
        this.authClient = authClient;
        this.valueAddedServiceDao = valueAddedServiceDao;
        this.requestHeaders = SharedUtil.convertMapToMultivaluedMap(serviceDefinition.getHeaders());
        serviceDefinition.getHeaders().forEach((key, value) -> log.debug(key + ":" + value));
    }

    /**
     * @return - Set of scac codes assigned to this client
     */
    @Override
    public Set<String> getScacs() {
        return serviceDefinition.getScacs();
    }

    /**
     * Default implementation:
     * - Validates INTTRA Value Added Service Request
     * - Maps INTTRA Value Added Service Request to Carrier's specific request
     * - Submits request to Carrier's API
     * - Maps Carrier Value Added Service response to INTTRA Value Added Service Response
     * - Persists Carrier and Inttra Response to DynamoDB
     *
     * @param inttraValueAddedServiceRequest - INTTRA Value Added Service Request
     * @return - INTTRA Value Added Service Response
     */
    @Override
    public ValueAddedServiceResponse process(ValueAddedServiceRequest inttraValueAddedServiceRequest, InttraPrincipal actor) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            inttraValueAddedServiceRequestValidator.validate(inttraValueAddedServiceRequest, actor);
            HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest = requestMapper.mapRequest(inttraValueAddedServiceRequest, actor);

            Response response = sendRequest(hapagLloydValueAddedServiceRequest);
            List<HapagLloydValueAddedService> hapagLloydValueAddedServiceResponse = response.readEntity(new GenericType<List<HapagLloydValueAddedService>>() {
            });
            ValueAddedServiceResponse inttraValueAddedServiceResponse = responseMapper.mapResponse(inttraValueAddedServiceRequest.getScacCode(), hapagLloydValueAddedServiceResponse, "");
            inttraValueAddedServiceResponse.setCarrierUniqueResponseId(String.valueOf(response.getHeaders().getFirst(X_GLOBAL_TRANSACTION_ID)));
            responseMapper.mapTotals(inttraValueAddedServiceRequest, inttraValueAddedServiceResponse);

            valueAddedServiceDao.save(actor, inttraValueAddedServiceRequest.getScacCode(), hapagLloydValueAddedServiceResponse, inttraValueAddedServiceResponse);
            return inttraValueAddedServiceResponse;
        } catch (ExecutionException e) {
           log.error("Error getting auth token :",e);
           return new ValueAddedServiceResponse();
        } finally {
            LocalDateTime endDateTime = LocalDateTime.now();
            log.debug("INTTRA to HapagLloyd VAS took {} ms", ChronoUnit.MILLIS.between(startDateTime, endDateTime));
        }
    }

    private Response sendRequest(HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest) throws ExecutionException {
        return client.makeApiCall(serviceDefinition.getMethod(),
                serviceDefinition.getUri(),
                serviceDefinition.getRetries(),
                getHeaders(),
                null,
                (request) -> request.post(Entity.json(hapagLloydValueAddedServiceRequest),
                        Response.class));
    }

    private MultivaluedMap<String, Object> getHeaders() throws ExecutionException {
        String token = TOKEN_TYPE_BEARER + " " + authClient.getToken();
        MultivaluedMap<String, Object> headers = this.requestHeaders;
        headers.putSingle(AUTHORIZATION, token);
        return headers;
    }
}

