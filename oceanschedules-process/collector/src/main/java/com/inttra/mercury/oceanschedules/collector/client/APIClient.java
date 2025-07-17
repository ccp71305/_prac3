package com.inttra.mercury.oceanschedules.collector.client;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

/**
 * Default client for making API requests
 */
@Slf4j
public class APIClient {
    public static final int DEFAULT_RETRY_LIMIT = 3;
    public static final int BASE_DELAY_IN_MILLI_SEC = 50;
    public static final int MAX_DELAY_IN_MILLI_SEC = 2000;
    private final Random random = new Random();

    private int retryLimit;
    private final Client client;

    @Inject
    public APIClient(Client client) {
        this.client = client;
        this.retryLimit = DEFAULT_RETRY_LIMIT;
    }

    public void setRetryLimit(int retryLimit) {
        this.retryLimit = retryLimit;
    }

    public <T, P> Optional<T> post(final String url,
                                   final MultivaluedMap<String, Object> headers,
                                   final P payload,
                                   final Class<T> response) {
        T result = sendRequest(url, headers, null, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
        return Optional.ofNullable(result);
    }

    public <T, P> Optional<T> post(final String url,
                                   final MultivaluedMap<String, Object> headers,
                                   final MultivaluedMap<String, P> params,
                                   final P payload,
                                   final GenericType<T> response) {
        T result = sendRequest(url, headers, null, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
        return Optional.ofNullable(result);
    }

    public <T, P> Optional<T> get(final String url,
                                  final MultivaluedMap<String, Object> headers,
                                  final MultivaluedMap<String, P> params,
                                  final Class<T> response) {
        T result = sendRequest(url, headers, params, (request) -> request.get(response));
        return Optional.ofNullable(result);
    }

    public <T, P> Optional<T> get(final String url,
                                  final MultivaluedMap<String, Object> headers,
                                  final MultivaluedMap<String, P> params,
                                  final String payload,
                                  final GenericType<T> response) {
        T result = sendRequest(url, headers, params, (request) -> request.get(response));
        return Optional.ofNullable(result);
    }

    @Timed
    private <T, P> T sendRequest(final String url,
                                 final MultivaluedMap<String, Object> headers,
                                 final MultivaluedMap<String, P> params,
                                 final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(url, params);
        final Invocation.Builder preparedRequest = prepareRequest(webTarget, headers);
        Exception lastException = null;

        int retry = 0;
        do {
            try {
                return function.apply(preparedRequest);
            } catch (ProcessingException pe) {
                log.warn("{} occurred while calling '{}' - {}", pe.getClass().getName(), webTarget.getUri(), pe.getMessage());
                lastException = pe;
            } catch (ServerErrorException se) {
                log.warn("ServerErrorException occurred while calling '{}' - {}", webTarget.getUri(), se.getMessage());
                lastException = se;
            }
            backoffDelay(++retry);
        } while (retry < retryLimit);

        throw new RuntimeException(String.format("Could not invoke url '%s' after %s retries.", url, retryLimit), lastException);
    }

    /**
     * Backoff strategy that uses a full jitter strategy for computing the next backoff delay. A full jitter
     * strategy will always compute a new random delay between 1 and the computed exponential backoff for each
     * subsequent request.
     * Minimum delay is defined in BASE_DELAY_IN_MILLI_SEC
     * Maximum delay is defined in MAX_DELAY_IN_MILLI_SEC
     * @param attempt Number of attempts made for a single request
     */
    private void backoffDelay(int attempt) {
        int retries = Math.min(attempt, retryLimit);
        int maxDelay = (int)Math.min((1L << retries) * (long)BASE_DELAY_IN_MILLI_SEC, (long)MAX_DELAY_IN_MILLI_SEC);
        long delay =  this.random.nextInt(maxDelay) + 1;
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            log.error("Error when applying backoff ",e);
        }
    }

    protected Invocation.Builder prepareRequest(final WebTarget webTarget, final MultivaluedMap<String, Object> headers) {
        return (headers != null && !headers.isEmpty())
                ? webTarget
                .request()
                .headers(headers)
                .accept(APPLICATION_JSON)
                : webTarget
                .request()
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
