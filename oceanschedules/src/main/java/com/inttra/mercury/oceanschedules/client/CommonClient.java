package com.inttra.mercury.oceanschedules.client;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.HttpMethod;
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

@Slf4j
public class CommonClient {
    private static final String API_ERROR_MESSAGE = "Failed request: ({}), making a {} request to service: {} with error: {}";
    private static final String RETRY_ERROR_MESSAGE = "Retryable error: ({}), making a {} request to service: {} with error: {}";
    private static final String FAILED_ERROR_MESSAGE = "Critical error: ({}), making a {} request to service: {} with error: {}";
    private final Client client;

    @Inject
    public CommonClient(Client client) {
        this.client = client;
    }

    public <T, U> T post(final String url, final U payload, final int retries, final MultivaluedMap<String, Object> headers, final Class<T> response) {
        return makeRequest(url, HttpMethod.POST, null, retries, headers, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, U> T post(final String url, final U payload, final int retries, final MultivaluedMap<String, Object> headers,  final GenericType<T> response) {
        return makeRequest(url, HttpMethod.POST, null, retries, headers, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, P, U> T postWithQueryParam(final String url, final MultivaluedMap<String, P> params, final U payload, final int retries, final MultivaluedMap<String, Object> headers,  final GenericType<T> response) {
        return makeRequest(url, HttpMethod.POST, params, retries, headers, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, P> T get(final String url, final MultivaluedMap<String, P> params, final int retries, final MultivaluedMap<String, Object> headers,  final Class<T> response) {
        return makeRequest(url, HttpMethod.GET, params, retries, headers,( request) -> request.get(response));
    }

    public <T, P> T get(final String url, final MultivaluedMap<String, P> params, final int retries, final MultivaluedMap<String, Object> headers,  final GenericType<T> response) {
        return makeRequest(url, HttpMethod.GET, params, retries, headers, (request) -> request.get(response));
    }

    private <T, P> T makeRequest(final String url,
                                 final String method,
                                 final MultivaluedMap<String, P> params,
                                 final int retries,
                                 final MultivaluedMap<String, Object> headers,
                                 final Function<Invocation.Builder, T> function) {
        long startTime = System.currentTimeMillis();
        final WebTarget webTarget = prepareWebTarget(url, params);
        Exception lastException = null;
        for (int i = 0; i < retries; i++) {
            final Invocation.Builder request = prepareRequest(webTarget, headers);
            try {
                T response = function.apply(request);
                log.debug("{} call: {} in (ms): {}", method, webTarget.getUri().toString(), (System.currentTimeMillis() - startTime));
                return response;
            } catch (NotAuthorizedException | ServerErrorException | NotFoundException wae) {
                lastException = wae;
                log.debug(RETRY_ERROR_MESSAGE, wae.getClass().getName(), method, webTarget.getUri().toString(), wae.getMessage());
            } catch (WebApplicationException wae) {
                log.error(API_ERROR_MESSAGE, wae.getClass().getName(), method, webTarget.getUri().toString(), wae.getMessage());
                return null;
            } catch (Exception wae) {
                log.error(FAILED_ERROR_MESSAGE, wae.getClass().getName(), method, webTarget.getUri().toString(), wae.getMessage());
                throw wae;
            }
        }
        throw new CommonClientException(String.format("Error calling %s after %s retries.", webTarget.getUri().toString(), retries), lastException);
    }

    private <P> WebTarget prepareWebTarget(final String url,
                                           final MultivaluedMap<String, P> params) {
        WebTarget target = client.target(url);

        if (params != null) {
            for (Map.Entry<String, List<P>> entry : params.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && entry.getValue().size() > 0) {
                    for (P value : entry.getValue()) {
                        target = target.queryParam(entry.getKey(), value);
                    }
                }
            }
        }
        return target;
    }

    protected Invocation.Builder prepareRequest(final WebTarget webTarget,
                                                final MultivaluedMap<String, Object> headers) {
        if (headers != null) {
            return webTarget
                    .request()
                    .headers(headers)
                    .accept(APPLICATION_JSON);
        }
        return webTarget
                .request()
                .accept(APPLICATION_JSON);
    }

}

