package com.inttra.mercury.oceanschedules.restclient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.controller.ElasticSearchAuthorizationFilter;
import com.inttra.mercury.oceanschedules.rto.InttraAuthorization;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.ws.rs.core.Response;

/**
 * This class manages authorization request configurations for external carrier requests as well as
 * inttra resources by evaluating requirements of the owner of the request. It will resolve the
 * required authorization api if necessary and inject credentials into the object.
 *
 */
public class AuthorizationService {

    private static final String SCHEDULE_TYPE = "schedule";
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
            return serviceLocator.getInttraOAuthResource();
        }
        return null;
    }

    public boolean applyCachedAuthorization(ServiceDiscoveryConfig serviceDiscoveryConfig) {
        if (serviceDiscoveryConfig.getOwner().equals(ResourceOwner.INTTRA.getOwner()) &&
                !serviceDiscoveryConfig.getType().equals(SCHEDULE_TYPE)) {
            String authToken = AUTH_CACHE.get(ResourceOwner.INTTRA.getOwner());
            if (authToken != null) {
                addAuthorizationToHeaders(serviceDiscoveryConfig, authToken);
                return true;
            }
        }
        return false;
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
        String owner = serviceDiscoveryConfig.getOwner();
        if (ResourceOwner.INTTRA.getOwner().equals(owner)) {
            InttraAuthorization inttraAuthorization = getInttraAuthorization(objectMapper,
                    authorizationResponse);
            String authorizationHeader = buildInttraAuthorizationHeader(inttraAuthorization);
            AUTH_CACHE.put(owner, authorizationHeader);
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

    public void invalidateOwnerCredentials(String owner) {
        AUTH_CACHE.remove(owner);
    }
}
