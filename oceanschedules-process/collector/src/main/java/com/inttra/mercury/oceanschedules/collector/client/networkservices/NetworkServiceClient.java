package com.inttra.mercury.oceanschedules.collector.client.networkservices;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.client.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.collector.client.networkservices.auth.model.Token;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MultivaluedMap;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;

/**
 * Makes POST and GET API calls to Network Services (INTTRA APIs on AWS platform)
 * Handles failures with access tokens (refresh when necessary)
 * Retries
 */
@Slf4j
public class NetworkServiceClient extends APIClient {

    private final AuthClient authClient;

    @Inject
    public NetworkServiceClient(Client client, AuthClient authClient) {
        super(client);
        this.authClient = authClient;
    }

    @Override
    protected Invocation.Builder prepareRequest(final WebTarget webTarget, final MultivaluedMap<String, Object> headers) {
        Token token = authClient.getToken();
        //initial case hack to avoid null. This allows lazy token creation.
        if (token == null || !token.isValid()) {
            authClient.newToken();
            token = authClient.getToken();
        }
        return webTarget
                .request()
                .header("Authorization", token.getTokenType() + " " + token.getAccessToken())
                .accept(APPLICATION_JSON);
    }
}
