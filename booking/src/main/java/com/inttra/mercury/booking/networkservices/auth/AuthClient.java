package com.inttra.mercury.booking.networkservices.auth;

import com.inttra.mercury.booking.networkservices.NetworkServiceConfig;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.util.annotation.Name;

import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.inject.Singleton;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.WebTarget;
import java.lang.reflect.Parameter;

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

    public Token getToken() {
        return token;
    }

    @ExternalCall(maxAttempts = 2)
    public synchronized boolean newToken() {
        if (token == null || !token.isValid()) {//Guard against generating tokens for every thread making a newToken request.
            long start = System.currentTimeMillis();
            WebTarget target = client.target(definition.getUri() );
            //Parameterstore has to be used here manually because this class is initialized during server configuration
            //and before ParameterStoreLookup has had a chance to decode the config.
            token = target.request()
                    .header("grant_type", "client_credentials")
                    .header("client_id", definition.getClientId())
                    .header("client_secret", definition.getClientSecret())
                    .get(Token.class);
            log.info("Get call: " + definition.getUri() + " in (ms): " + (System.currentTimeMillis() - start));
            return true;
        }
        return false;
    }
}
