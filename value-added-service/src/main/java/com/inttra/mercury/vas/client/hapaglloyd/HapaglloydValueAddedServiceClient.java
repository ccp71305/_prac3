package com.inttra.mercury.vas.client.hapaglloyd;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.client.ExternalValueAddedServiceClient;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.mappers.hapaglloyd.HapaglloydToInttraValuesAddedServiceResponseMapper;
import com.inttra.mercury.vas.mappers.hapaglloyd.InttraToHapaglloydValueAddedServiceRequestMapper;
import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedService;
import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForHapaglloyd;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

import static javax.ws.rs.core.HttpHeaders.AUTHORIZATION;

@Slf4j
public class HapaglloydValueAddedServiceClient implements ExternalValueAddedServiceClient {
    private static final String SERVICE_KEY_NAME = "hapaglloydVas";
    private static final String TOKEN_TYPE_BEARER = "Bearer";
    private final MultivaluedMap<String, Object> requestHeaders;
    private final ExternalValueAddedServiceDefinition serviceDefinition;
    private final InttraToHapaglloydValueAddedServiceRequestMapper requestMapper;
    private final HapaglloydToInttraValuesAddedServiceResponseMapper responseMapper;
    private final InttraValueAddedServiceRequestValidatorForHapaglloyd inttraValueAddedServiceRequestValidator;
    private final ExternalClient client;
    private final HapaglloydAuthClient authClient;
    private final ValueAddedServiceDao valueAddedServiceDao;

    @Inject
    public HapaglloydValueAddedServiceClient(@Named(SERVICE_KEY_NAME) ExternalValueAddedServiceDefinition serviceDefinition,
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
     *  @param inttraValueAddedServiceRequest - INTTRA Value Added Service Request
     * @return - INTTRA Value Added Service Response
     */
    @Override
    public ValueAddedServiceResponse process(ValueAddedServiceRequest inttraValueAddedServiceRequest, InttraPrincipal actor) {
        log.debug("HL process");
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            inttraValueAddedServiceRequestValidator.validate(inttraValueAddedServiceRequest, actor);
            HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest = requestMapper.mapRequest(inttraValueAddedServiceRequest, actor);
            List<HapagLloydValueAddedService> hapagLloydValueAddedServiceResponse = sendRequest(hapagLloydValueAddedServiceRequest);
            log.debug("hapagLloydValueAddedServiceResponse == > " + SharedUtil.toJsonString(hapagLloydValueAddedServiceResponse));
            ValueAddedServiceResponse inttraValueAddedServiceResponse = responseMapper.mapResponse(inttraValueAddedServiceRequest.getScacCode(), hapagLloydValueAddedServiceResponse, "");
            valueAddedServiceDao.save(actor, inttraValueAddedServiceRequest.getScacCode(), hapagLloydValueAddedServiceResponse, inttraValueAddedServiceResponse);
            log.debug("inttraValueAddedServiceResponse == > " + SharedUtil.toJsonString(inttraValueAddedServiceResponse));
            return inttraValueAddedServiceResponse;
        } finally {
            LocalDateTime endDateTime = LocalDateTime.now();
            log.debug("INTTRA to HapagLloyd VAS took {} ms", ChronoUnit.MILLIS.between(startDateTime, endDateTime));
        }
    }

    private List<HapagLloydValueAddedService> sendRequest(HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest) {
        return client.makeApiCall(serviceDefinition.getMethod(),
                serviceDefinition.getUri(),
                serviceDefinition.getRetries(),
                getHeaders(),
                null,
                (request) -> request.post(Entity.json(hapagLloydValueAddedServiceRequest),
                        new GenericType<List<HapagLloydValueAddedService>>() {}));
    }

    private MultivaluedMap<String, Object> getHeaders() {
        String token = TOKEN_TYPE_BEARER + " " + authClient.getToken();
        MultivaluedMap<String, Object> headers = this.requestHeaders;
        headers.putSingle(AUTHORIZATION, token);
        return headers;
    }
}

