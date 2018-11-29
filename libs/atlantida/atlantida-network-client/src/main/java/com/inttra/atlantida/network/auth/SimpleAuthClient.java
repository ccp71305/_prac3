package com.inttra.atlantida.network.auth;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;

@Slf4j
@Singleton
public class SimpleAuthClient implements AuthClient {
    private static final String GET_TOKEN_PATH = "/auth";
    private final Client jerseyClient;
    private final String uri;
    private final String clientId;
    private final String clientSecret;
    private AccessToken token;

    @Inject
    public SimpleAuthClient(final Client jerseyClient, String hostBaseUri, String clientId, String clientSecret) {
        this.jerseyClient = jerseyClient;
        this.uri = hostBaseUri + GET_TOKEN_PATH;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    @Override
    public synchronized AccessToken requestToken() {
        if (token == null) {
            token = newToken();
        }
        return token;
    }

    @Override
    public synchronized void invalidateToken() {
        token = null;
    }

    private Token newToken() {
        final long start = System.currentTimeMillis();
        final WebTarget target = jerseyClient.target(uri);
        final Invocation.Builder invocation = target.request()
                .header("grant_type", "client_credentials")
                .header("client_id", clientId)
                .header("client_secret", clientSecret);
        final Token token = invocation.get(Token.class);
        log.info("Auth: access token has been refreshed in (ms): " + (System.currentTimeMillis() - start));
        return token;
    }
}
