package com.inttra.mercury.oceanschedules.client.networkservices;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.model.Token;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;

/**
 * Makes POST and GET API calls to Network Services (INTTRA APIs on AWS platform)
 * Handles failures with access tokens (refresh when necessary)
 * Retries
 */
@Slf4j
public class NetworkServiceClient extends CommonClient {
    private static final int retryLimit = 3;
    private final AuthClient authClient;

    @Inject
    public NetworkServiceClient(Client client, AuthClient authClient) {
        super(client);
        this.authClient = authClient;
    }

    public <T, U> T post(final String url, final U payload, final Class<T> response) {
        return post(url, payload, retryLimit, null, response);
    }

    public <T, U> T post(final String url, final U payload, final GenericType<T> response) {
        return post(url, payload, retryLimit, null, response);
    }

    public <T, P> T get(final String url, final MultivaluedMap<String, P> params, final Class<T> response) {
        return get(url, params, retryLimit, null, response);
    }

    public <T, P> T get(final String url, final MultivaluedMap<String, P> params, final GenericType<T> response) {
        return get(url, params, retryLimit, null, response);
    }


    @Override
    protected Invocation.Builder prepareRequest(final WebTarget webTarget,
                                                final MultivaluedMap<String, Object> headers) {
        authClient.newToken();
        Token token = authClient.getToken();
        return webTarget
                .request()
                .header("Authorization", token.getTokenType() + " " + token.getAccessToken())
                .accept(APPLICATION_JSON);
    }

}

