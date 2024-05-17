package com.inttra.mercury.oceanschedules.process.common.networkservices;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.auth.Token;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Slf4j
public class NetworkServiceClient {

    private final AuthClient authClient;
    private final Client client;

    //TODO: Consider making this configurable
    private static final int retryLimit = 2;

    @Inject
    public NetworkServiceClient(Client client, AuthClient authClient) {
        this.client = client;
        this.authClient = authClient;
    }

    public <T, U> T put(final String url, final U payload, final Class<T> response) {
        return putInternal(url, (request) -> request.put(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, U> T put(final String url, final U payload, final GenericType<T> response) {
        return putInternal(url, (request) -> request.put(Entity.entity(payload, APPLICATION_JSON), response));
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
        int retry = 0;
        while (retry < retryLimit) {
            final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
            try {
                T response = function.apply(preparedRequest);
                log.debug("Post call: " + url + " in (ms): " + (System.currentTimeMillis() - start));
                return response;
            } catch (WebApplicationException wae) {
                int returnStatus = handleException(webTarget, wae, "POST");
                if (returnStatus == 404) {
                    return null;
                } else if (returnStatus == 401) {
                    retry++;
                } else {
                    throw wae;
                }
            }
        }
        throw new WebApplicationException(String.format("Failed authorization after %d retries", retryLimit), 401);
    }

    private <T, P> T getInternal(final String path,
            final MultivaluedMap<String, P> params,
            final Function<Invocation.Builder, T> function) {
        long start = System.currentTimeMillis();
        final WebTarget webTarget = prepareWebTarget(path, params);
        int retry = 0;
        while (retry < retryLimit) {
            final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
            try {
                T response = function.apply(preparedRequest);
                log.debug("Get call: " + path + " in (ms): " + (System.currentTimeMillis() - start));
                return response;
            } catch (WebApplicationException wae) {
                int returnStatus = handleException(webTarget, wae, "GET");
                if (returnStatus == 404) {
                    return null;
                } else if (returnStatus == 401) {
                    retry++;
                } else {
                    throw wae;
                }
            }
        }
        throw new WebApplicationException(String.format("Failed authorization after %d retries", retryLimit), 401);
    }

    private <T> T putInternal(final String url, final Function<Invocation.Builder, T> function) {
        long start = System.currentTimeMillis();
        final WebTarget webTarget = prepareWebTarget(url, null);
        int retry = 0;
        while (retry < retryLimit) {
            final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
            try {
                T response = function.apply(preparedRequest);
                log.debug("Put call: " + url + " in (ms): " + (System.currentTimeMillis() - start));
                return response;
            } catch (WebApplicationException wae) {
                int returnStatus = handleException(webTarget, wae, "PUT");
                if (returnStatus == 404) {
                    return null;
                } else if (returnStatus == 401) {
                    retry++;
                } else {
                    throw wae;
                }
            }
        }
        throw new WebApplicationException(String.format("Failed authorization after %d retries", retryLimit), 401);
    }

    private int handleException(final WebTarget webTarget,
            final WebApplicationException wae,
            final String method) {
        final String url = webTarget.getUri().toString();
        int httpStatusCode = wae.getResponse().getStatus();
        if (httpStatusCode == 401) {
            log.debug("HTTP 401 Unauthorized was returned, Retrying {} with new token - {}", url, wae.getMessage());
            authClient.newToken();
        } else if (httpStatusCode == 404) {
            log.debug("404 occurred while calling {} to service: {} - {}", method, url, wae.getMessage());
        } else {
            log.error("Exception occurred while calling {} to service: {} - {}", method, url, wae.getMessage());
        }
        return httpStatusCode;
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
                if (entry.getKey() == null || entry.getValue() == null || entry.getValue().size() == 0) {
                    continue;
                } else if (entry.getValue().size() == 1) {
                    target = target.queryParam(entry.getKey(), entry.getValue().get(0));
                } else {
                    for (P value : entry.getValue()) {
                        target = target.queryParam(entry.getKey(), value);
                    }
                }
            }
        }
        return target;
    }
}
