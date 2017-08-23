package com.inttra.mercury.oceanschedules.restclient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.config.ParameterStore;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.controller.ElasticSearchAuthorizationFilter;
import com.inttra.mercury.oceanschedules.rto.InttraAuthorization;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.resources.util.HttpHeaderEnum;

import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * This class manages authorization request configurations for external carrier requests as well as
 * inttra resources by evaluating requirements of the owner of the request. It will resolve the
 * required authorization api if necessary and inject credentials into the object.
 *
 */
public class AuthorizationService {
    private static final String CLIENT_ID = "client_id";
    private static final String CLIENT_SECRET = "client_secret";

    private final ServiceLocator serviceLocator;

    /*
     * TODO::use cache to limit api requests and add retry functionality
     * temporary cache only inserting now
     */
    private static final Map<String, String> AUTH_CACHE = new ConcurrentHashMap<>();

    @Inject
    public AuthorizationService(ServiceLocator serviceLocator) {
        this.serviceLocator = serviceLocator;
    }

    /**
     * Based on a resource owner, return the proper ServiceDiscoveryConfig describing how to request
     * for authorization. This method is used by the OceanSchedulesRestExchangeService to
     * authenticate with a service as a preliminary step to making a secured api call
     *
     * @param owner is the owner of a secure endpoint
     * @return ServiceDiscoveryConfig describing an api to call to get authorization
     */
    public ServiceDiscoveryConfig getAuthorizationApi(String owner) {
        if (ResourceOwner.INTTRA.getOwner().equals(owner)) {
            final ServiceDiscoveryConfig oAuthResource = serviceLocator.getInttraOAuthResource();
            setUpCredentials(oAuthResource.getHeaders());
            return oAuthResource;
        }
        return null;
    }

    /**
     * Using an authorization response, this method determined how to extract and apply those
     * authorizations to a secure rest api request. This is handled here because carriers as well as
     * inttra api calls have different security constraints on secure api requests
     *
     * @param serviceDiscoveryConfig is the secure request configuration requiring applied
     * authorizations
     * @param authorizationResponse the result of the authorization api resolved by
     * getAuthorizationApi()
     * @param objectMapper pre-configured object mapper to be used in extracting authorizations from
     * the authorizationResponse, ie. header, payload
     */
    public void applyAuthorizationToRequest(ServiceDiscoveryConfig serviceDiscoveryConfig,
            Response authorizationResponse, ObjectMapper objectMapper) {
        if (ResourceOwner.INTTRA.getOwner().equals(serviceDiscoveryConfig.getOwner())) {
            InttraAuthorization inttraAuthorization = getInttraAuthorization(objectMapper,
                    authorizationResponse);
            String authorizationHeader = buildInttraAuthorizationHeader(inttraAuthorization);
            AUTH_CACHE.put(ResourceOwner.INTTRA.getOwner(), authorizationHeader);
            addAuthorizationToHeaders(serviceDiscoveryConfig, authorizationHeader);
        }
    }

    public ElasticSearchAuthorizationFilter getElasticSearchAuthorizationFilter() {
        ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter =
                new ElasticSearchAuthorizationFilter();
        elasticSearchAuthorizationFilter.setInttraScheduleResource(serviceLocator.
                getInttraScheduleResource());
        return elasticSearchAuthorizationFilter;
    }

    private String buildInttraAuthorizationHeader(InttraAuthorization inttraAuthorization) {
        String authorizationHeader = inttraAuthorization.getTokenType() + " " + inttraAuthorization.
                getAccessToken();
        return authorizationHeader;
    }

    private void addAuthorizationToHeaders(ServiceDiscoveryConfig serviceDiscoveryConfig,
            String authorizationHeader) {
        Map<String, String> headers = serviceDiscoveryConfig.getHeaders();
        if (headers == null) {
            headers = new HashMap<>();
        }
        headers.put(HttpHeaderEnum.AUTHORIZATION.getAttribute(), authorizationHeader);
        serviceDiscoveryConfig.setHeaders(headers);
    }

    private InttraAuthorization getInttraAuthorization(ObjectMapper objectMapper,
            Response authorizationResponse) {
        return RestClientResponseResolver.mapResponseEntity(objectMapper, authorizationResponse,
                InttraAuthorization.class).get(0);
    }


    /**
     * Assuming sensitive data is stored in AWS Parameter Store
     * and client id/password are parameter names (if start with "awsps:").
     *
     * Sensitive data is delivered and decrypted at the moment of application start.
     * Parameter names are replaced with their values once are built.
     */
    private void setUpCredentials(Map<String, String> headers) {
        if (headers != null && headers.containsKey(CLIENT_ID) &&  headers.containsKey(CLIENT_SECRET)) {
            final ParameterStore parameterStore = new ParameterStore();
            headers.put(CLIENT_ID, parameterStore.fetch(headers.get(CLIENT_ID)));
            headers.put(CLIENT_SECRET, parameterStore.fetch(headers.get(CLIENT_SECRET)));
        }
    }
}
