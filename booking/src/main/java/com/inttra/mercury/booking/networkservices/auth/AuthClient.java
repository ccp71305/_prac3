package com.inttra.mercury.booking.networkservices.auth;

import com.inttra.mercury.booking.networkservices.NetworkServiceConfig;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.config.ParameterStoreLookup;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.WebTarget;

@Singleton
@Slf4j
public class AuthClient {
    private final NetworkServiceConfig config;
    private final ParameterStoreLookup parameterStoreLookup;
    private final Client client;
    private Token token;

    @Inject
    public AuthClient(Client client, NetworkServiceConfig config, ParameterStoreLookup parameterStoreLookup) {
        this.client = client;
        this.config = config;
        this.parameterStoreLookup = parameterStoreLookup;
        newToken();
    }

    public Token getToken() {
        return token;
    }

    @ExternalCall(maxAttempts = 2)
    public synchronized boolean newToken() {
        if (token == null || !token.isValid()) {//Guard against generating tokens for every thread making a newToken request.
            long start = System.currentTimeMillis();
            WebTarget target = client.target(config.getAuthEndpointUrl());
            token = target.request()
                    .header("grant_type", "client_credentials")
                    .header("client_id", parameterStoreLookup.lookup(config.getClientId()))
                    .header("client_secret", parameterStoreLookup.lookup(config.getClientSecret()))
                    .get(Token.class);
            log.info("Get call: " + config.getAuthEndpointUrl() + " in (ms): " + (System.currentTimeMillis() - start));
            return true;
        }
        return false;
    }
}
