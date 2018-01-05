package com.inttra.mercury.booking.client;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import lombok.extern.slf4j.Slf4j;



@Singleton
@Slf4j
public class AuthClient {

    static final String GET_TOKEN_PATH = "/network/auth";
    private static final String SERVICE_NAME = "auth";
    private final Client jerseyClient;
    private final ServiceDefinition authService;
    private Token token;

    @Inject
    public AuthClient(final Client jerseyClient, final ServiceLocator serviceLocator) {
        this.jerseyClient = jerseyClient;
        this.authService =
                serviceLocator
                        .findService(SERVICE_NAME)
                        .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
    }

    public synchronized Token getToken() {
        if (token == null || !token.isValid()) {
            token = generateNewToken();
        }
        return token;
    }

    private Token generateNewToken() {
        final long start = System.currentTimeMillis();
        final String uri = authService.getUri() + GET_TOKEN_PATH;
        final WebTarget target = jerseyClient.target(uri);
        final Invocation.Builder invocation =
                target
                        .request()
                        .header("grant_type", "client_credentials")
                        .header("client_id", authService.getClientId())
                        .header("client_secret", authService.getClientSecret());
        final Token token = invocation.get(Token.class);
        log.info("Get call: " + uri + " in (ms): " + (System.currentTimeMillis() - start));
        return token;
    }
}
