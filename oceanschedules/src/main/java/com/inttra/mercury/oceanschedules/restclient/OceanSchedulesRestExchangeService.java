package com.inttra.mercury.oceanschedules.restclient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.InttraAuthorization;
import com.inttra.mercury.oceanschedules.service.AuthorizationService;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;

import java.util.List;
import java.util.Map.Entry;
import java.util.Optional;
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
 * This class is extended by api service classes to provide the functionality of
 * making rest calls
 *
 */
@Slf4j
public class OceanSchedulesRestExchangeService implements RestExchangeService {

    private final RestClientErrorResolver restClientErrorResolver = new RestClientErrorResolver();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);

    private final Client client;
    private final AuthorizationService authorizationService;

    @Inject
    public OceanSchedulesRestExchangeService(Client client, AuthorizationService authorizationService) {
        this.client = client;
        this.authorizationService = authorizationService;
    }

    @Override
    public <T> List<T> exchange(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
        if (null == serviceDiscoveryRTO || null == responseClass) {
            log.error("Required information not provided to perform request");
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
        }
        if(serviceDiscoveryRTO.isAuthorizationRequired()) {
            Optional<ServiceDiscoveryConfig> authorizationApi = authorizationService.getAuthorizationApi(serviceDiscoveryRTO.getOwner());
            if(authorizationApi.isPresent()) {
                List<Response> authorizationResponse = doPerformRestRequest(authorizationApi.get(), Response.class);
                authorizationService.applyAuthorizationToRequest(serviceDiscoveryRTO, authorizationResponse.get(0), OBJECT_MAPPER);
            }
        }
        return doPerformRestRequest(serviceDiscoveryRTO, responseClass);
    }

    private <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) throws MercuryOSServiceException {
        WebTarget webTarget = buildWebTarget(serviceDiscoveryRTO);
        if (null == webTarget) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_WEBTARGET_BUILD_FAILURE);
        } else {
            if (null != serviceDiscoveryRTO.getQueryParams()) {
                for (Entry queryParam : serviceDiscoveryRTO.getQueryParams().entrySet()) {
                    if (null != queryParam.getKey()) {
                        webTarget = webTarget.queryParam(queryParam.getKey().toString(), queryParam.getValue());
                    }
                }
            }
            return handleRestRequest(serviceDiscoveryRTO.getMethod(), webTarget, serviceDiscoveryRTO.getPayload(), responseClass);
        }
    }

    private WebTarget buildWebTarget(ServiceDiscoveryConfig serviceDiscoveryRTO) {
        WebTarget webTarget = null;
        if (null != serviceDiscoveryRTO
                && null != serviceDiscoveryRTO.getProtocol() && !serviceDiscoveryRTO.getProtocol().isEmpty()
                && null != serviceDiscoveryRTO.getDomain() && !serviceDiscoveryRTO.getDomain().isEmpty()
                && null != serviceDiscoveryRTO.getBaseUri() && !serviceDiscoveryRTO.getBaseUri().isEmpty()) {
            String url = serviceDiscoveryRTO.getProtocol() + "://"
                    + serviceDiscoveryRTO.getDomain();
            if (null != serviceDiscoveryRTO.getPort() && !serviceDiscoveryRTO.getPort().isEmpty()) {
                url = url + ":" + serviceDiscoveryRTO.getPort();
            }
            url = url + serviceDiscoveryRTO.getBaseUri();
            if (null != serviceDiscoveryRTO.getPath() && !serviceDiscoveryRTO.getPath().isEmpty()) {
                url = url + serviceDiscoveryRTO.getPath();
            }
            webTarget = client.target(url);
            if (ResourceOwner.INTTRA.getOwner().equals(serviceDiscoveryRTO.getOwner()) && "schedule".equals(serviceDiscoveryRTO.getType())) {
                //webTarget.register(ElasticSearchAuthorizationFilter.class);
                String x = "a";
            }
        }
        return webTarget;
    }

    private <T> List<T> handleRestRequest(String httpMethod, WebTarget webTarget, Object payload, Class<T> responseClass) {
        if (null != httpMethod && null != webTarget && null != responseClass) {
            try {
                List<T> responseData = null;
                Response responseEntity;
                switch (httpMethod) {
                    case HttpMethod.GET:
                        responseEntity = handleGetRequest(webTarget);
                        responseData = RestClientResponseResolver.resolveGetResponse(OBJECT_MAPPER, responseEntity, responseClass);
                        break;
                    case HttpMethod.POST:
                        responseEntity = handlePostRequest(webTarget, payload);
                        responseData = RestClientResponseResolver.resolvePostResponse(OBJECT_MAPPER, responseEntity, responseClass);
                        break;
                    case HttpMethod.PUT:
                        responseEntity = handlePutRequest(webTarget, payload);
                        responseData = RestClientResponseResolver.resolvePutResponse(OBJECT_MAPPER, responseEntity, responseClass);
                        break;
                    case HttpMethod.DELETE:
                        responseEntity = handleDeleteRequest(webTarget);
                        responseData = RestClientResponseResolver.resolveDeleteResponse(OBJECT_MAPPER, responseEntity, responseClass);
                        break;
                    default:
                        throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_UNKNOWN_METHOD_REQUEST);
                }
                return responseData;

            } catch (ProcessingException | IllegalStateException pex) {
                log.error("Rest client exception -> ", pex);
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
            }
        } else {
            log.error("Required information not provided to perform request");
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);
        }
    }

    private Response handleGetRequest(WebTarget webTarget) {
        if (null != webTarget) {
            Invocation.Builder request = webTarget.request();
            request = applyDefaultGetHeaders(request);
            log.debug("Making external GET request to " + webTarget);
            Response responseEntity = performGetRequest(request);
            restClientErrorResolver.checkErrorResponse(responseEntity);
            return responseEntity;
        } else {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE);
        }
    }

    private Response handlePostRequest(WebTarget webTarget, Object payload) {
        if (null != webTarget) {
            Invocation.Builder request = webTarget.request();
            request = applyDefaultPostHeaders(request);
            log.debug("Making external POST request to " + webTarget + " with payload = " + payload);
            Response responseEntity = performPostRequest(request, payload);
            restClientErrorResolver.checkErrorResponse(responseEntity);
            return responseEntity;
        } else {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE);
        }
    }

    private Response handlePutRequest(WebTarget webTarget, Object payload) {
        if (null != webTarget) {
            Invocation.Builder request = webTarget.request(MediaType.APPLICATION_JSON);
            request = applyDefaultPutHeaders(request);
            log.debug("Making external PUT request to " + webTarget + " with payload = " + payload);
            Response responseEntity = performPutRequest(request, payload);
            restClientErrorResolver.checkErrorResponse(responseEntity);
            return responseEntity;
        } else {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE);
        }
    }

    private Response handleDeleteRequest(WebTarget webTarget) {
        if (null != webTarget) {
            Invocation.Builder request = webTarget.request(MediaType.APPLICATION_JSON);
            request = applyDefaultDeleteHeaders(request);
            log.debug("Making external DELETE request to " + webTarget);
            Response responseEntity = performDeleteRequest(request);
            restClientErrorResolver.checkErrorResponse(responseEntity);
            return responseEntity;
        } else {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE);
        }
    }

    private Response performGetRequest(Invocation.Builder request) {
        try {
            return request.get(Response.class);
        } catch (ProcessingException ex) {
            log.error("Encountered Exception -> ", ex);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE);
        }
    }

    private Response performPostRequest(Invocation.Builder request, Object payload) {
        try {
            log.debug("performPostRequest() payload json -> " + OBJECT_MAPPER.writeValueAsString(payload));
            return request.post(Entity.json((String) OBJECT_MAPPER.writeValueAsString(payload)), Response.class);
        } catch (JsonProcessingException | ProcessingException ex) {
            log.error("Encountered Exception -> ", ex);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE);
        }
    }

    private Response performPutRequest(Invocation.Builder request, Object payload) {
        try {
            return request.put(Entity.entity(OBJECT_MAPPER.writeValueAsString(payload), MediaType.APPLICATION_JSON), Response.class);
        } catch (JsonProcessingException | ProcessingException ex) {
            log.error("Encountered Exception -> ", ex);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE);
        }
    }

    private Response performDeleteRequest(Invocation.Builder request) {
        try {
            return request.delete(Response.class);
        } catch (ProcessingException ex) {
            log.error("Encountered Exception -> ", ex);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE);
        }
    }
}
