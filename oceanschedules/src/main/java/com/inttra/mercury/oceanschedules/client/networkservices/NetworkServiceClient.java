package com.inttra.mercury.oceanschedules.client.networkservices;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.model.Token;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.function.Function;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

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

    @Override
    protected <T> T handleRequestAndResponse(final WebTarget webTarget,
                                             final String method,
                                             final int retries,
                                             final MultivaluedMap<String, Object> headers,
                                             final Function<Invocation.Builder, T> function,
                                             final long startTime) {
        Exception lastException = null;
        for (int i = 0; i < retries; i++) {
            final Invocation.Builder request = prepareRequest(webTarget, headers);
            try {
                return function.apply(request);
            } catch (NotAuthorizedException | ServerErrorException | NotFoundException wae) {
                lastException = wae;
                log.warn(RETRY_ERROR_MESSAGE, wae.getClass().getName(), method, webTarget.getUri().toString(), wae.getMessage(), wae.getResponse().getEntity());
            } catch (WebApplicationException wae) {
                log.error(API_ERROR_MESSAGE, wae.getClass().getName(), method, webTarget.getUri().toString(), wae.getMessage(), wae.getResponse());
                return null;
            } catch (Exception wae) {
                log.error(CRITICAL_ERROR_MESSAGE, wae.getClass().getName(), method, webTarget.getUri().toString(), wae.getMessage());
                throw wae;
            }
        }
        throw new CommonClientException(String.format("Error calling %s after %s retries.", webTarget.getUri().toString(), retries), lastException);
    }
}

