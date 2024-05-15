package com.inttra.mercury.visibility.inbound.networkservices;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.networkservices.exception.NetworkServicesException;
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

@Slf4j
public class NetworkServicesUserClient {
    private static final int RETRY_LIMIT = 3;
    private static final int BASE_DELAY_IN_MILLISEC = 50;
    private static final int MAX_DELAY_IN_MILLISEC = 2000;
    private final Client client;
    private final Random random = new Random();

    @Inject
    public NetworkServicesUserClient(Client client) {
        this.client = client;
    }

    public <T, U> T post(final String url, final U payload, final String token, final Class<T> response) {
        return internalRequest(url, null, token, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, U> T post(final String url, final U payload, final String token, final GenericType<T> response) {
        return internalRequest(url, null, token, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, P> Optional<T> get(final String url, final MultivaluedMap<String, P> params, final String token, final Class<T> response) {
        T result = internalRequest(url, params, token, (request) -> request.get(response));
        return Optional.ofNullable(result);
    }

    public <T, P> Optional<T> get(final String url, final MultivaluedMap<String, P> params, final String token, final GenericType<T> response) {
        T result = internalRequest(url, params, token, (request) -> request.get(response));
        return Optional.ofNullable(result);
    }

    public <T, U> T put(final String url, final U payload, final String token, final Class<T> response) {
        return internalRequest(url, null, token, (request) -> request.put(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, U> T put(final String url, final U payload, final String token, final GenericType<T> response) {
        return internalRequest(url, null, token, (request) -> request.put(Entity.entity(payload, APPLICATION_JSON), response));
    }

    @Timed
    private <T, P> T internalRequest(final String url,
                                     final MultivaluedMap<String, P> params,
                                     final String token,
                                     final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(url, params);
        final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget, token);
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
        } while (retry < RETRY_LIMIT);

        throw new NetworkServicesException(String.format("Could not invoke url '%s' after %s retries.", url, RETRY_LIMIT), lastException);
    }

    private Invocation.Builder prepareAuthenticatedRequest(final WebTarget webTarget, String token) {
        return webTarget
                .request()
                .header("Authorization", token)
                .accept(APPLICATION_JSON);
    }

    private <P> WebTarget prepareWebTarget(final String url,
                                           final MultivaluedMap<String, P> params) {
        WebTarget target = client.target(url);
        if (params != null) {
            for (Map.Entry<String, List<P>> entry : params.entrySet()) {
                if (entry.getKey() != null || entry.getValue() != null) {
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

    /**
     * Backoff strategy that uses a full jitter strategy for computing the next backoff delay. A full jitter
     * strategy will always compute a new random delay between 1 and the computed exponential backoff for each
     * subsequent request.
     * Minimum delay is defined in BASE_DELAY_IN_MILLISEC
     * Maximum delay is defined in MAX_DELAY_IN_MILLISEC
     * @param attempt Number of attempts made for a single request
     */
    private void backoffDelay(int attempt) {
        int retries = Math.min(attempt, RETRY_LIMIT);
        int maxDelay = (int)Math.min((1L << retries) * (long)BASE_DELAY_IN_MILLISEC, (long)MAX_DELAY_IN_MILLISEC);
        long delay =  this.random.nextInt(maxDelay) + 1;
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            log.error("Error when applying backoff ",e);
        }
    }
}
