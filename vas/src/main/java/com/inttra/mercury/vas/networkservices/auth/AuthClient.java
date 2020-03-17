package com.inttra.mercury.vas.networkservices.auth;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.WebTarget;

/**
 * Retrieve and save access tokens for Network Services
 * (Network Services refers to INTTRA APIs on the AWS platform)
 */
@Singleton
@Slf4j
public class AuthClient {
    private static final String GRANT_TYPE = "grant_type";
    private static final String CLIENT_CREDENTIALS = "client_credentials";
    private static final String CLIENT_ID = "client_id";
    private static final String CLIENT_SECRET = "client_secret";
    private static final String SERVICE_KEY = "auth";
    private static final int RETRY_LIMIT = 3;

    private final ServiceDefinition definition;
    private final Client client;
    private Token token;

    @Inject
    public AuthClient(Client client,
                      @Named(SERVICE_KEY) ServiceDefinition definition) {
        this.client = client;
        this.definition = definition;
        if (Strings.isNullOrEmpty(definition.getClientId())) {
            throw new IllegalArgumentException("Auth Client ID is missing or empty");
        }
        if (Strings.isNullOrEmpty(definition.getClientId())) {
            throw new IllegalArgumentException("Auth Client ID is missing or empty");
        }
        if (Strings.isNullOrEmpty(definition.getClientSecret())) {
            throw new IllegalArgumentException("Auth Client Secret is missing or empty");
        }
        this.token = null;
    }

    public Token getToken() {
        // Ensure requested token is valid
        if (token == null || !token.isValid()) {
            newToken();
        }
        return token;
    }

    private synchronized void newToken() {
        WebTarget target = client.target(definition.getUri());
        for (int i = 0 ; i < RETRY_LIMIT; i++) {
            try {
                token = target.request()
                        .header(GRANT_TYPE, CLIENT_CREDENTIALS)
                        .header(CLIENT_ID, definition.getClientId())
                        .header(CLIENT_SECRET, definition.getClientSecret())
                        .get(Token.class);
                break;
            } catch (WebApplicationException e) {
                log.warn("Failed to get new token - Attempt {}", i + 1, e);
                token = null;
            }
        }
        if (token == null) {
            throw new WebApplicationException("Could not retrieve a new token");
        }
    }
}
