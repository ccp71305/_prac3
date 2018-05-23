package com.inttra.mercury.bouncebackemail.networkservices.auth;

import com.inttra.mercury.auth.model.Token;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class AuthClient {
    private final String AUTH_ENDPOINT = "auth";
    private final Client client;
    private Token token;

    private final String NETWORK_SERVICE_URI = System.getenv("NETWORK_SERVICE_URI");
    private final String CLIENT_ID = System.getenv("CLIENT_ID");;
    private final String CLIENT_SECRET = System.getenv("CLIENT_SECRET");;

    @Inject
    public AuthClient(final Client client) {
        this.client = client;
        this.token = null;
    }

    public synchronized Token getToken() {
        if (token == null || !token.isValid()) {
            token = generateNewToken();
        }
        return token;
    }

    private Token generateNewToken() {
        final long start = System.currentTimeMillis();
        final String uri = NETWORK_SERVICE_URI + "/" + AUTH_ENDPOINT;
        final WebTarget target = client.target(uri);
        final Invocation.Builder invocation = target.request()
            .header("grant_type", "client_credentials")
            .header("client_id", CLIENT_ID)
            .header("client_secret", CLIENT_SECRET);
        final Token token = invocation.get(Token.class);
        log.info("Get call: " + uri + " in (ms): " + (System.currentTimeMillis() - start));
        return token;
    }
}
