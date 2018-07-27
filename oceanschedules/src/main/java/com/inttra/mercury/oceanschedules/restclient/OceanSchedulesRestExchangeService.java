package com.inttra.mercury.oceanschedules.restclient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.exception.MercurySecurityException.MER_SEC_EX;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.controller.CarrierRequestTimerFilter;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.ResourceType;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.HttpMethod;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

/**
 * This class is the entry point for handling restful api calls. It requires ServiceDiscoveryConfig
 * objects that describe an api request and will handle the flow of the exchange
 */
@Slf4j
@Singleton
public class OceanSchedulesRestExchangeService implements RestExchangeService {

    private static final String SCHEDULE_TYPE = ResourceType.SCHEDULE.getType();
    private final RestClientErrorResolver restClientErrorResolver = new RestClientErrorResolver();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private final Map<String, ResourceOwner> authRequestOwnerLocks = new HashMap<>();
    private final int retryCount;

    private final Client client;
    private final AuthorizationService authorizationService;

    @Inject
    public OceanSchedulesRestExchangeService(Client client,
                                             AuthorizationService authorizationService, OceanSchedulesConfig oceanSchedulesConfig) {
        this.authorizationService = authorizationService;
        client.register(authorizationService.getElasticSearchAuthorizationFilter());
        CarrierRequestTimerFilter carrierRequestTimerFilter = new CarrierRequestTimerFilter();
        carrierRequestTimerFilter.setSubscribedCarrierUris(oceanSchedulesConfig.getServiceDiscovery().getCarrierResources());
        client.register(carrierRequestTimerFilter);
        this.client = client;
        for (ResourceOwner owner : ResourceOwner.values()) {
            authRequestOwnerLocks.put(owner.getOwner(), owner);
        }
        retryCount = oceanSchedulesConfig.getApiBehavior().getRestClientRetryCount();
    }

    /**
     * This method is the entry point for exchanging a rest request configuration for an external
     * resource response
     *
     * @param <T>                 is the type of class the requester would like returned
     * @param serviceDiscoveryRTO holds the request configuration
     * @param responseClass       tells the method what object the requester should return
     * @return a list of rest objects resulting from the rest uri request
     */
    @Override
    public <T> List<T> exchange(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
        if (serviceDiscoveryRTO == null || responseClass == null) {
            log.error("Required information not provided to perform request");
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
        }
        return doPerformRestRequestWithRetry(serviceDiscoveryRTO, responseClass);
    }

    private <T> List<T> doPerformRestRequestWithRetry(ServiceDiscoveryConfig serviceDiscoveryRTO,
                                                      Class<T> responseClass) {
        for (int r = 0; r <= retryCount; r++) {
            try {
                if (serviceDiscoveryRTO.isAuthorizationRequired() && !SCHEDULE_TYPE.equals(
                        serviceDiscoveryRTO.getType())) {
                    applySecurityAuthorizations(serviceDiscoveryRTO);
                }
                return doPerformRestRequest(serviceDiscoveryRTO, responseClass);
            } catch (MercuryUuidException mue) {
                if (mue.getErrorCode() == MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED.getErrorCode()) {
                    if (r < retryCount) {
                        log.warn("Resource unauthorized using cached authorization. Invalidating " +
                                "current owner authorization");
                    }
                    authorizationService.invalidateCachedOwnerAuthorization(serviceDiscoveryRTO);
                }
                if (r == retryCount) {
                    throw mue;
                }
            }
        }
        throw new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
    }

    private void applySecurityAuthorizations(ServiceDiscoveryConfig serviceDiscoveryRTO) {
        if (authorizationService.applyCachedAuthorization(serviceDiscoveryRTO)) {
            return;
        }
        String owner = serviceDiscoveryRTO.getOwner();
        synchronized (getAuthRequestLockByResourceOwner(owner)) {
            if (authorizationService.applyCachedAuthorization(serviceDiscoveryRTO)) {
                return;
            }
            ServiceDiscoveryConfig authorizationApi = authorizationService.getAuthorizationApi(
                    owner);
            if (authorizationApi != null) {
                List<Response> authorizationResponse = doPerformRestRequest(authorizationApi,
                        Response.class);
                authorizationService.applyAndStoreNewAuthorization(serviceDiscoveryRTO,
                        authorizationResponse.get(0), OBJECT_MAPPER);
            } else {
                log.error("Failed to add required authorizations for api call -> " +
                        serviceDiscoveryRTO.toString());
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_FAILURE_TO_ADD_AUTHORIZATIONS);
            }
        }
    }

    private ResourceOwner getAuthRequestLockByResourceOwner(String owner) {
        if (mapContainsKey(authRequestOwnerLocks, owner)) {
            return authRequestOwnerLocks.get(owner);
        }
        return authRequestOwnerLocks.get(ResourceOwner.UNKNOWN.getOwner());
    }

    private <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO,
                                             Class<T> responseClass) {
        WebTarget webTarget = buildWebTarget(serviceDiscoveryRTO);
        if (webTarget == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_WEBTARGET_BUILD_FAILURE);
        } else {
            webTarget = addQueryParameters(serviceDiscoveryRTO.getQueryParams(), webTarget);
            return handleRestRequest(serviceDiscoveryRTO.getMethod(), webTarget,
                    serviceDiscoveryRTO.getHeaders(), serviceDiscoveryRTO.getPayload(),
                    responseClass);
        }
    }

    private WebTarget buildWebTarget(ServiceDiscoveryConfig serviceDiscoveryRTO) {
        WebTarget webTarget = null;
        if (serviceDiscoveryRTO != null &&
                serviceDiscoveryRTO.getProtocol() != null && !serviceDiscoveryRTO.getProtocol().
                isEmpty() &&
                serviceDiscoveryRTO.getDomain() != null && !serviceDiscoveryRTO.getDomain().
                isEmpty() &&
                serviceDiscoveryRTO.getBaseUri() != null && !serviceDiscoveryRTO.getBaseUri().
                isEmpty()) {
            String url = serviceDiscoveryRTO.getProtocol() + "://" +
                    serviceDiscoveryRTO.getDomain();
            if (serviceDiscoveryRTO.getPort() != null && !serviceDiscoveryRTO.getPort().isEmpty()) {
                url = url + ":" + serviceDiscoveryRTO.getPort();
            }
            url = url + serviceDiscoveryRTO.getBaseUri();
            if (serviceDiscoveryRTO.getPath() != null && !serviceDiscoveryRTO.getPath().isEmpty()) {
                url = url + serviceDiscoveryRTO.getPath();
            }
            webTarget = client.target(url);
        }
        return webTarget;
    }

    private <T> List<T> handleRestRequest(String httpMethod, WebTarget webTarget,
                                          Map<String, String> headers, Object payload, Class<T> responseClass) {
        if (httpMethod == null) {
            log.error("Request details not provided to perform request");
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
        } else {
            try {
                switch (httpMethod) {
                    case HttpMethod.GET:
                        return handleGetRequest(webTarget, headers, responseClass);
                    case HttpMethod.POST:
                        return handlePostRequest(webTarget, headers, payload, responseClass);
                    case HttpMethod.PUT:
                        return handlePutRequest(webTarget, headers, payload, responseClass);
                    case HttpMethod.DELETE:
                        return handleDeleteRequest(webTarget, headers, responseClass);
                    default:
                        throw new MercuryOSServiceException(
                                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_UNKNOWN_METHOD_REQUEST);
                }
            } catch (ProcessingException | IllegalStateException pex) {
                log.error("handleRestRequest-> {}", FunctionUtils.throwableToString(pex));
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
        }
    }

    private <T> List<T> handleGetRequest(WebTarget webTarget, Map<String, String> headers,
                                         Class<T> responseClass) {
        Invocation.Builder request = buildGetRequest(webTarget, headers);
        Response responseEntity = performGetRequest(request);
        restClientErrorResolver.checkErrorResponse(responseEntity);
        List<T> responseData = RestClientResponseResolver.resolveGetResponse(OBJECT_MAPPER,
                responseEntity, responseClass);
        return responseData;
    }

    private <T> List<T> handlePostRequest(WebTarget webTarget, Map<String, String> headers,
                                          Object payload, Class<T> responseClass) {
        Invocation.Builder request = buildPostRequest(webTarget, headers);
        Response responseEntity = performPostRequest(request, payload);
        restClientErrorResolver.checkErrorResponse(responseEntity);
        List<T> responseData = RestClientResponseResolver.resolvePostResponse(OBJECT_MAPPER,
                responseEntity, responseClass);
        return responseData;
    }

    private <T> List<T> handlePutRequest(WebTarget webTarget, Map<String, String> headers,
                                         Object payload, Class<T> responseClass) {
        Invocation.Builder request = buildPutRequest(webTarget, headers);
        Response responseEntity = performPutRequest(request, payload);
        restClientErrorResolver.checkErrorResponse(responseEntity);
        List<T> responseData = RestClientResponseResolver.resolvePutResponse(OBJECT_MAPPER,
                responseEntity, responseClass);
        return responseData;
    }

    private <T> List<T> handleDeleteRequest(WebTarget webTarget, Map<String, String> headers,
                                            Class<T> responseClass) {
        Invocation.Builder request = buildDeleteRequest(webTarget, headers);
        Response responseEntity = performDeleteRequest(request);
        restClientErrorResolver.checkErrorResponse(responseEntity);
        List<T> responseData = RestClientResponseResolver.resolveDeleteResponse(OBJECT_MAPPER,
                responseEntity, responseClass);
        return responseData;
    }

    private Invocation.Builder buildGetRequest(WebTarget webTarget, Map<String, String> headers) {
        if (webTarget != null) {
            Invocation.Builder request = webTarget.request();
            request = applyDefaultGetHeaders(request);
            request = applyCustomHeaders(request, headers);
            return request;
        } else {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE);
        }
    }

    private Invocation.Builder buildPostRequest(WebTarget webTarget, Map<String, String> headers) {
        if (webTarget != null) {
            Invocation.Builder request = webTarget.request();
            request = applyDefaultPostHeaders(request);
            request = applyCustomHeaders(request, headers);
            return request;
        } else {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE);
        }
    }

    private Invocation.Builder buildPutRequest(WebTarget webTarget, Map<String, String> headers) {
        if (webTarget != null) {
            Invocation.Builder request = webTarget.request(MediaType.APPLICATION_JSON);
            request = applyDefaultPutHeaders(request);
            request = applyCustomHeaders(request, headers);
            return request;
        } else {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE);
        }
    }

    private Invocation.Builder buildDeleteRequest(WebTarget webTarget, Map<String, String> headers) {
        if (webTarget != null) {
            Invocation.Builder request = webTarget.request(MediaType.APPLICATION_JSON);
            request = applyDefaultDeleteHeaders(request);
            request = applyCustomHeaders(request, headers);
            return request;
        } else {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE);
        }
    }

    private Response performGetRequest(Invocation.Builder request) {
        try {
            return request.get(Response.class);
        } catch (ProcessingException ex) {
            log.error("performGetRequest-> {}", FunctionUtils.throwableToString(ex));
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE);
        }
    }

    private Response performPostRequest(Invocation.Builder request, Object payload) {
        try {
            if (payload instanceof String) {
                return request.post(Entity.json(payload),
                        Response.class);
            }
            return request.post(Entity.json((String) OBJECT_MAPPER.writeValueAsString(payload)),
                    Response.class);
        } catch (JsonProcessingException | ProcessingException ex) {
            log.error("performPostRequest-> {}", FunctionUtils.throwableToString(ex));
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE);
        }
    }

    private Response performPutRequest(Invocation.Builder request, Object payload) {
        try {
            return request.put(Entity.entity(OBJECT_MAPPER.writeValueAsString(payload),
                    MediaType.APPLICATION_JSON), Response.class);
        } catch (JsonProcessingException | ProcessingException ex) {
            log.error("performPutRequest-> {}", FunctionUtils.throwableToString(ex));
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE);
        }
    }

    private Response performDeleteRequest(Invocation.Builder request) {
        try {
            return request.delete(Response.class);
        } catch (ProcessingException ex) {
            log.error("performDeleteRequest-> {}", FunctionUtils.throwableToString(ex));
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE);
        }
    }

    /**
     * Converts a serviceConfig object to a Request URL, as a string
     *
     * @param serviceConfig - Service API configuration
     * @return String
     */
    public String convertServiceConfigToRequestString(ServiceDiscoveryConfig serviceConfig) {
        if (serviceConfig == null) {
            return "MISSING API CONFIGURATION";
        }
        StringBuilder sb = new StringBuilder(256);
        sb.append(serviceConfig.getProtocol())
                .append("://")
                .append(serviceConfig.getDomain());
        if (!Strings.isNullOrEmpty(serviceConfig.getPort())) {
            sb.append(":").append(serviceConfig.getPort());
        }
        sb.append(serviceConfig.getBaseUri());
        if (!Strings.isNullOrEmpty(serviceConfig.getPath())) {
            sb.append(serviceConfig.getPath());
        }
        Map<String, Object> queryParameters = serviceConfig.getQueryParams();
        if (null != queryParameters) {
            sb.append("?");
            for (Map.Entry queryParam : queryParameters.entrySet()) {
                sb.append(queryParam.getKey().toString())
                        .append("=")
                        .append(queryParam.getValue())
                        .append("&");
            }
            if (sb.length() > 1) {
                sb.setLength(sb.length() - 1);
            }
        }
        return sb.toString();
    }
}
