package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;

/**
 * handles applying or re-applying authorizations to secure external api
 * requests
 *
 */
public class AuthorizationService {

    private final ServiceLocator serviceLocator;

    @Inject
    public AuthorizationService(ServiceLocator serviceLocator) {
        this.serviceLocator = serviceLocator;
    }

    public ServiceDiscoveryConfig getAuthorizationApi(String owner) {
        //TODO::will get carrier authorization based on carrier
        
        return null;
    }

}
