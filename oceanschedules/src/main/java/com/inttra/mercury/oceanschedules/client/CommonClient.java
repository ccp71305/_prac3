package com.inttra.mercury.oceanschedules.client;

import com.google.inject.Inject;
import com.inttra.mercury.log.MercuryRequestConsoleLogAppender;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.HttpMethod;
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
public abstract class CommonClient {
    protected static final String API_ERROR_MESSAGE = "Failed request: ({}), making a {} request to service: {} with error: {}, response: {}";
    protected static final String RETRY_ERROR_MESSAGE = "Retryable error: ({}), making a {} request to service: {} with error: {}, response: {}";
    protected static final String CRITICAL_ERROR_MESSAGE = "Critical error: ({}), making a {} request to service: {} with error: {}";
    private static final MercuryRequestConsoleLogAppender messageBuilder = new MercuryRequestConsoleLogAppender();
    private final Client client;

    @Inject
    public CommonClient(Client client) {
        this.client = client;
    }

    public <T, P> T post(final String url, final MultivaluedMap<String, P> payload, final int retries, final MultivaluedMap<String, Object> headers,  final GenericType<T> response) {
        return makeRequest(url, HttpMethod.POST, null, retries, headers, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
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
        return handleRequestAndResponse(webTarget, method, retries, headers, function, startTime);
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

    protected abstract <T> T handleRequestAndResponse(final WebTarget webTarget,
                                             final String method,
                                             final int retries,
                                             final MultivaluedMap<String, Object> headers,
                                             final Function<Invocation.Builder, T> function,
                                             final long startTime);

}

