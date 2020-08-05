package com.inttra.mercury.vas.client.cma;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.client.ExternalValueAddedServiceClient;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.mappers.cma.CmaToInttraValuesAddedServiceResponseMapper;
import com.inttra.mercury.vas.mappers.cma.InttraToCmaValueAddedServiceRequestMapper;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceRequest;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceResponse;
import com.inttra.mercury.vas.model.cma.auth.AuthResponse;
import com.inttra.mercury.vas.model.cma.constants.Locale;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForCma;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Set;

import static javax.ws.rs.core.HttpHeaders.AUTHORIZATION;
import static javax.ws.rs.core.MediaType.APPLICATION_JSON;

@Slf4j
public class CmaValueAddedServiceClient implements ExternalValueAddedServiceClient {
    private static final String SERVICE_KEY_NAME = "cmaVas";
    private static final String TOKEN_TYPE_BEARER = "Bearer";
    private final ExternalValueAddedServiceDefinition serviceDefinition;
    private final InttraToCmaValueAddedServiceRequestMapper requestMapper;
    private final CmaToInttraValuesAddedServiceResponseMapper responseMapper;
    private final InttraValueAddedServiceRequestValidatorForCma inttraValueAddedServiceRequestValidator;
    private final ExternalClient client;
    private final CmaAuthClient cmaAuthClient;
    private final ValueAddedServiceDao valueAddedServiceDao;

    @Inject
    public CmaValueAddedServiceClient(@Named(SERVICE_KEY_NAME) ExternalValueAddedServiceDefinition serviceDefinition,
                                      ExternalClient client,
                                      InttraToCmaValueAddedServiceRequestMapper requestMapper,
                                      CmaToInttraValuesAddedServiceResponseMapper responseMapper,
                                      InttraValueAddedServiceRequestValidatorForCma inttraValueAddedServiceRequestValidator,
                                      CmaAuthClient cmaAuthClient,
                                      ValueAddedServiceDao valueAddedServiceDao) {
        this.serviceDefinition = serviceDefinition;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.inttraValueAddedServiceRequestValidator = inttraValueAddedServiceRequestValidator;
        this.client = client;
        this.cmaAuthClient = cmaAuthClient;
        this.valueAddedServiceDao = valueAddedServiceDao;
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
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            inttraValueAddedServiceRequestValidator.validate(inttraValueAddedServiceRequest, actor);
            CmaValueAddedServiceRequest cmaValueAddedServiceRequest = requestMapper.mapRequest(inttraValueAddedServiceRequest);
            CmaValueAddedServiceResponse cmaValueAddedServiceResponse = sendRequest(cmaValueAddedServiceRequest);
            String locale = (cmaValueAddedServiceRequest.getLocale() == null) ? Locale.en_US.name() : cmaValueAddedServiceRequest.getLocale().name();
            ValueAddedServiceResponse inttraValueAddedServiceResponse = responseMapper.mapResponse(inttraValueAddedServiceRequest.getScacCode(), locale, cmaValueAddedServiceResponse);
            valueAddedServiceDao.save(actor, inttraValueAddedServiceRequest.getScacCode(), cmaValueAddedServiceResponse, inttraValueAddedServiceResponse);
            return inttraValueAddedServiceResponse;
        } finally {
            LocalDateTime endDateTime = LocalDateTime.now();
            log.info("INTTRA VAS request/response took {} ms", ChronoUnit.MILLIS.between(startDateTime, endDateTime));
        }
    }

    private CmaValueAddedServiceResponse sendRequest(CmaValueAddedServiceRequest carrierValueAddedServiceRequest) {
        return client.makeApiCall(serviceDefinition.getMethod(),
                serviceDefinition.getUri(),
                serviceDefinition.getRetries(),
                getHeaders(),
                null,
                (request) -> request.post(Entity.entity(carrierValueAddedServiceRequest, APPLICATION_JSON), CmaValueAddedServiceResponse.class));
    }

    private String getAuthToken() {
        AuthResponse authResponse = cmaAuthClient.sendRequest();
        if (authResponse == null || Strings.isNullOrEmpty(authResponse.getAccess_token())) {
            throw new WebApplicationException("Could not retrieve CMA Auth token", Response.Status.FORBIDDEN);
        }
        return authResponse.getAccess_token();
    }

    private MultivaluedMap<String, Object> getHeaders() {
        String token = TOKEN_TYPE_BEARER + " " + getAuthToken();
        Map<String, Object> headers = Map.of(AUTHORIZATION, token);
        return SharedUtil.convertMapToMultivaluedMap(headers);
    }

}

