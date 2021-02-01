package com.inttra.mercury.client;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;

@Singleton
@Slf4j
public class AuthClient {

    private final String SERVICE_KEY = "auth";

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

    public synchronized Token getToken() {
        if (token == null || !token.isValid()) {
            token = newToken();
        }
        return token;
    }

    private Token newToken() {
        final WebTarget target = client.target(definition.getUri());
        final Invocation.Builder invocation = target.request()
                .header("grant_type", "client_credentials")
                .header("client_id", definition.getClientId())
                .header("client_secret", definition.getClientSecret());
        final Token token = invocation.get(Token.class);
        return token;
    }
}
