package com.inttra.mercury.oceanschedules.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import javax.ws.rs.core.Response;

/**
 * handles applying or re-applying authorizations to secure external api
 * requests
 *
 */
public class AuthorizationService {

    private final ServiceLocator serviceLocator;
    
    //temporary cache
    private static final Map<String, String> AUTH_CACHE = new ConcurrentHashMap<>();

    @Inject
    public AuthorizationService(ServiceLocator serviceLocator) {
        this.serviceLocator = serviceLocator;
    }

    public Optional<ServiceDiscoveryConfig> getAuthorizationApi(String owner) {
        if(ResourceOwner.INTTRA.getOwner().equals(owner)) {
            return Optional.ofNullable(serviceLocator.getInttraOAuthResource());
        }
        return Optional.empty();
    }

    public void applyAuthorizationToRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Response authorizationResponse, ObjectMapper objectMapper) {
        if(ResourceOwner.INTTRA.getOwner().equals(serviceDiscoveryRTO.getOwner())) {
            
        }
    }

}
