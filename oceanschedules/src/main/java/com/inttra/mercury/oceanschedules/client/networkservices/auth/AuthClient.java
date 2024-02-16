package com.inttra.mercury.oceanschedules.client.networkservices.auth;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.model.Token;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.inject.Singleton;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.WebTarget;

/**
 * Retrieve and save access tokens for Network Services
 * (Network Services refers to INTTRA APIs on the AWS platform)
 */
@Singleton
@Slf4j
public class AuthClient {
    private final static String GRANT_TYPE = "grant_type";
    private final static String CLIENT_CREDENTIALS = "client_credentials";
    private final static String CLIENT_ID = "client_id";
    private final static String CLIENT_SECRET = "client_secret";
    private final static String SERVICE_KEY = "auth";

    private final ServiceDefinition definition;
    private final Client client;
    private Token token;

    @Inject
    public AuthClient(Client client,
                      @Named(SERVICE_KEY) ServiceDefinition definition) {
        this.client = client;
        this.definition = definition;
        this.token = null;
    }

    public Token getToken() {
        return token;
    }

    //TODO: Add retry mechanism
    public synchronized boolean newToken() {
        if (token == null || !token.isValid()) {//Guard against generating tokens for every thread making a newToken request.
            long start = System.currentTimeMillis();
            WebTarget target = client.target(definition.getUri());
            //Parameterstore has to be used here manually because this class is initialized during server configuration
            //and before ParameterStoreLookup has had a chance to decode the config.
            token = target.request()
                    .header(GRANT_TYPE, CLIENT_CREDENTIALS)
                    .header(CLIENT_ID, definition.getClientId())
                    .header(CLIENT_SECRET, definition.getClientSecret())
                    .get(Token.class);
            log.debug("Get call: " + definition.getUri() + " in (ms): " + (System.currentTimeMillis() - start));
            return true;
        }
        return false;
    }
}
