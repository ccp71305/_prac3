package com.inttra.mercury.oceanschedules.client.networkservices;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.model.Token;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotAuthorizedException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.ServerErrorException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
import java.util.function.Function;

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

