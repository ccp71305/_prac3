package com.inttra.mercury.oceanschedules.client.networkservices;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.model.Token;
import com.inttra.mercury.oceanschedules.exception.NetworkServiceException;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotAuthorizedException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.ServerErrorException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;

/**
 * Makes POST and GET API calls to Network Services (INTTRA APIs on AWS platform)
 * Handles failures with access tokens (refresh when necessary)
 * Retries
 */
@Slf4j
public class NetworkServiceClient {
    private static final int retryLimit = 3;
    private static final String ERROR_MESSAGE = "{} making a {} request to service: {} with error: {}";

    private final AuthClient authClient;
    private final Client client;

    @Inject
    public NetworkServiceClient(Client client, AuthClient authClient) {
        this.client = client;
        this.authClient = authClient;
    }

    public <T, U> T post(final String url, final U payload, final Class<T> response) {
        return postInternal(url, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, U> T post(final String url, final U payload, final GenericType<T> response) {
        return postInternal(url, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, P> T get(final String url, final MultivaluedMap<String, P> params, final Class<T> response) {
        return getInternal(url, params, (request) -> request.get(response));
    }

    public <T, P> T get(final String url, final MultivaluedMap<String, P> params, final GenericType<T> response) {
        return getInternal(url, params, (request) -> request.get(response));
    }

    private <T> T postInternal(final String url, final Function<Invocation.Builder, T> function) {
        long start = System.currentTimeMillis();
        final WebTarget webTarget = prepareWebTarget(url, null);
        return makeRequest(start, webTarget, "POST", function);
    }

    private <T, P> T getInternal(final String path,
                                 final MultivaluedMap<String, P> params,
                                 final Function<Invocation.Builder, T> function) {
        long start = System.currentTimeMillis();
        final WebTarget webTarget = prepareWebTarget(path, params);
        return makeRequest(start, webTarget, "GET", function);
    }

    private <T, P> T makeRequest(long startTime,
                                 final WebTarget webTarget,
                                 String method,
                                 final Function<Invocation.Builder, T> function) {
        Exception lastException = null;
        for (int i = 0; i < retryLimit; i++) {
            final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
            try {
                T response = function.apply(preparedRequest);
                log.debug("{} call: {} in (ms): {}", method, webTarget.getUri().toString(), (System.currentTimeMillis() - startTime));
                return response;
            } catch (NotAuthorizedException wae) {
                lastException = wae;
                log.debug(ERROR_MESSAGE, "NotAuthorizedException", method, webTarget.getUri().toString(), wae.getMessage());
                authClient.newToken();
            } catch (ServerErrorException wae) {
                lastException = wae;
                log.debug(ERROR_MESSAGE, "ServerErrorException", method, webTarget.getUri().toString(), wae.getMessage());
            } catch (NotFoundException wae) {
                lastException = wae;
                log.debug(ERROR_MESSAGE, "NotFoundException", method, webTarget.getUri().toString(), wae.getMessage());
            } catch (WebApplicationException wae) {
                log.error(ERROR_MESSAGE, "WebApplicationException", method, webTarget.getUri().toString(), wae.getMessage());
                throw wae;
            }
        }
        throw new NetworkServiceException(String.format("Could not connect / retrieve %s from network after %s retries.", webTarget.getUri().toString(), retryLimit), lastException);
    }

    private Invocation.Builder prepareAuthenticatedRequest(final WebTarget webTarget) {
        Token token = authClient.getToken();
        //initial case hack to avoid null. This allows lazy token creation.
        if (token == null) {
            authClient.newToken();
            token = authClient.getToken();
        }
        return webTarget
                .request()
                .header("Authorization", token.getTokenType() + " " + token.getAccessToken())
                .accept(APPLICATION_JSON);
    }

    private <P> WebTarget prepareWebTarget(final String url,
                                           final MultivaluedMap<String, P> params) {
        WebTarget target = client.target(url);

        if (params != null) {
            for (Map.Entry<String, List<P>> entry : params.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && entry.getValue().size() > 0) {
                    if (entry.getValue().size() == 1) {
                        target = target.queryParam(entry.getKey(), entry.getValue().get(0));
                    } else {
                        for (P value : entry.getValue()) {
                            target = target.queryParam(entry.getKey(), value);
                        }
                    }
                }
            }
        }
        return target;
    }
}

