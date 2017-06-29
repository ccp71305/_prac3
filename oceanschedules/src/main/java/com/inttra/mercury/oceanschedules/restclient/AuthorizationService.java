package com.inttra.mercury.oceanschedules.restclient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.restclient.RestClientResponseResolver;
import com.inttra.mercury.oceanschedules.rto.InttraAuthorization;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.ws.rs.core.Response;

/**
 * handles applying or re-applying authorizations to secure external api
 * requests
 *
 */
public class AuthorizationService {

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

    public ServiceDiscoveryConfig getAuthorizationApi(String owner) {
        if(ResourceOwner.INTTRA.getOwner().equals(owner)) {
            return serviceLocator.getInttraOAuthResource();
        }
        return null;
    }

    public void applyAuthorizationToRequest(ServiceDiscoveryConfig serviceDiscoveryConfig, Response authorizationResponse, ObjectMapper objectMapper) {
        if(ResourceOwner.INTTRA.getOwner().equals(serviceDiscoveryConfig.getOwner())) {
            InttraAuthorization inttraAuthorization = RestClientResponseResolver.mapSingleEntityString(objectMapper, authorizationResponse.readEntity(String.class), InttraAuthorization.class);
            String authorizationHeader = inttraAuthorization.getTokenType() + " " + inttraAuthorization.getAccessToken();
            AUTH_CACHE.put(ResourceOwner.INTTRA.getOwner(), authorizationHeader);
            Map<String, String> headers = serviceDiscoveryConfig.getHeaders();
            if(null == headers) {
                headers = new HashMap<>();
            }
            headers.put(HttpHeaderEnum.AUTHORIZATION.getAttribute(), authorizationHeader);
            serviceDiscoveryConfig.setHeaders(headers);
        }
    }

}
