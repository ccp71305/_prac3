package com.inttra.mercury.oceanschedules.restclient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.controller.ElasticSearchAuthorizationFilter;
import com.inttra.mercury.oceanschedules.rto.InttraAuthorization;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.ResourceType;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import javax.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

/**
 * This class manages authorization request configurations for external carrier requests as well as
 * inttra resources by evaluating requirements of the owner of the request. It will resolve the
 * required authorization api if necessary and inject credentials into the object.
 *
 */
@Singleton
@Slf4j
public class AuthorizationService {

    private static final List<String> INTTRA_ELASTIC_TYPES = Lists.newArrayList(ResourceType.SCHEDULE.getType(), ResourceType.CARRIER_ID.getType());
    private static final String AUTHORIZATION_HEADER = HttpHeaderEnum.AUTHORIZATION.getAttribute();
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
     * Builds an ElasticSearchAuthorizationFilter, holding the elastic search service discovery
     * config, to be added to a jersey rest client implementation
     *
     * @return
     */
    public ElasticSearchAuthorizationFilter getElasticSearchAuthorizationFilter() {
        ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter =
                new ElasticSearchAuthorizationFilter();
        elasticSearchAuthorizationFilter.setInttraScheduleResource(serviceLocator.
                getInttraScheduleResource());
        return elasticSearchAuthorizationFilter;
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

    /**
     * If found in the auth cache, this method will appropriately add the authorizations to the
     * ServiceDiscoveryConfig object based on the requirements of the request owner
     *
     * @param serviceDiscoveryConfig
     * @return true if the cached authorization was applied to the serviceDiscoveryConfig, and false
     * if the there is no cached authorization available
     */
    public boolean applyCachedAuthorization(ServiceDiscoveryConfig serviceDiscoveryConfig) {
        if (isInttraElasticResource(serviceDiscoveryConfig)) {
            String authToken = AUTH_CACHE.get(ResourceOwner.INTTRA.getOwner());
            if (authToken != null) {
                addAuthorizationHeader(serviceDiscoveryConfig, authToken);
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
    public void applyAndStoreNewAuthorization(ServiceDiscoveryConfig serviceDiscoveryConfig,
            Response authorizationResponse, ObjectMapper objectMapper) {
        String owner = serviceDiscoveryConfig.getOwner();
        if (isInttraElasticResource(serviceDiscoveryConfig)) {
            InttraAuthorization inttraAuthorization = getInttraAuthorization(objectMapper,
                    authorizationResponse);
            String authorizationHeader = buildInttraAuthorizationHeader(inttraAuthorization);
            AUTH_CACHE.put(owner, authorizationHeader);
            addAuthorizationHeader(serviceDiscoveryConfig, authorizationHeader);
        }
    }

    /**
     * This method removes, found to be invalid, credentials from the auth cache previously used in
     * a ServiceDiscoveryConfig request
     *
     * @param serviceDiscoveryConfig
     */
    public void invalidateCachedOwnerAuthorization(ServiceDiscoveryConfig serviceDiscoveryConfig) {
        String owner = serviceDiscoveryConfig.getOwner();
        AUTH_CACHE.remove(owner, extractCachedOwnerAuthorization(serviceDiscoveryConfig));
    }

    private String buildInttraAuthorizationHeader(InttraAuthorization inttraAuthorization) {
        String authorizationHeader = inttraAuthorization.getTokenType() + " " + inttraAuthorization.
                getAccessToken();
        return authorizationHeader;
    }

    private void addAuthorizationHeader(ServiceDiscoveryConfig serviceDiscoveryConfig,
            String authorizationHeader) {
        Map<String, String> headers = serviceDiscoveryConfig.getHeaders();
        if (headers == null) {
            headers = new HashMap<>();
        }
        headers.put(HttpHeaderEnum.AUTHORIZATION.getAttribute(), authorizationHeader);
        serviceDiscoveryConfig.setHeaders(headers);
    }

    private String extractCachedOwnerAuthorization(ServiceDiscoveryConfig serviceDiscoveryConfig) {
        if (ResourceOwner.INTTRA.getOwner().equals(serviceDiscoveryConfig.getOwner())) {
            Map<String, String> headers = serviceDiscoveryConfig.getHeaders();
            if (mapContainsKey(headers, AUTHORIZATION_HEADER)) {
                return headers.get(AUTHORIZATION_HEADER);
            }
        }
        return null;
    }

    private InttraAuthorization getInttraAuthorization(ObjectMapper objectMapper,
            Response authorizationResponse) {
        return RestClientResponseResolver.mapResponseEntity(objectMapper, authorizationResponse,
                InttraAuthorization.class).get(0);
    }

    private boolean isInttraElasticResource(ServiceDiscoveryConfig serviceDiscoveryConfig){
        return ResourceOwner.INTTRA.getOwner().equals(serviceDiscoveryConfig.getOwner()) &&
                !INTTRA_ELASTIC_TYPES.contains(serviceDiscoveryConfig.getType());
    }
}
