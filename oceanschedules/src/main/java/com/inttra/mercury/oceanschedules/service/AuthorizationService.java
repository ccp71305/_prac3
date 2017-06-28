package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import java.util.Map;
import javax.ws.rs.client.Client;

/**
 * handles applying or re-applying authorizations to secure external api
 * requests
 *
 */
public class AuthorizationService extends OceanSchedulesRestExchangeService {

    private final ServiceLocator serviceLocator;

    @Inject
    public AuthorizationService(Client client, ServiceLocator serviceLocator) {
        this.client = client;
        this.serviceLocator = serviceLocator;
    }

    public void setAuthorizations(ServiceDiscoveryConfig subscribedCarrierResource) {
        //TODO::will get carrier authorization based on carrier
        Map<String, String> queryParams = subscribedCarrierResource.getQueryParams();
        queryParams.put("Authorization", "Bearer mytoken");
    }

}
