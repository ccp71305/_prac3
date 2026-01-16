package com.inttra.mercury.cargo.visibility.networkservices;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.cargo.visibility.networkservices.auth.AuthClient;
import com.inttra.mercury.cargo.visibility.networkservices.auth.Token;
import com.inttra.mercury.cargo.visibility.networkservices.exception.NetworkServicesException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;

import java.net.SocketTimeoutException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Slf4j
public class NetworkServiceClient {

    private final AuthClient authClient;
    private final Client client;

    @Inject
    public NetworkServiceClient(Client client, AuthClient authClient) {
        this.client = client;
        this.authClient = authClient;
    }

    public <T, U> T post(final String url, final U payload, final Class<T> response) {
        return postInternal(url, request -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, U> T post(final String url, final U payload, final GenericType<T> response) {
        return postInternal(url, request -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, P> Optional<T> get(final String url, final MultivaluedMap<String, P> params, final Class<T> response) {
        return getInternal(url, params, request -> request.get(response));
    }

    public <T, P> Optional<T> get(final String url, final MultivaluedMap<String, P> params, final GenericType<T> response) {
        return getInternal(url, params, request -> request.get(response));
    }

    @Timed
    private <T> T postInternal(final String url, final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(url, null);
        final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
        Exception lastException = null;
        for (int i = 0; i < 3; i++) {
            try {
                return function.apply(preparedRequest);
            } catch (ProcessingException pe) {
                if (pe.getCause() instanceof SocketTimeoutException) {
                    log.warn("SocketTimeOutException occurred while calling POST to service: {}: {}", webTarget.getUri(), pe.getMessage());
                } else {
                    log.warn("ProcessingException occurred while calling POST to service: {}: {}", webTarget.getUri(), pe.getMessage());
                }
                lastException = pe;
            } catch (NotAuthorizedException nae) {
                if (i > 1) {
                    log.warn("NotAuthorizedException occurred while calling POST to service: {}: {}", webTarget.getUri(), nae.getMessage());
                }
                authClient.newToken();
            } catch (ServerErrorException see) {
                log.warn("ServerErrorException occurred while calling POST to service: {}: {}", webTarget.getUri(), see.getMessage());
                lastException = see;
            } catch (NotFoundException nfe) {
                log.warn("NotFoundException occurred while calling POST to service: {}: {}", webTarget.getUri(), nfe.getMessage());
                lastException = nfe;
            } catch (WebApplicationException wae) {
                log.warn("WebApplicationException occurred while calling POST to service: {}", webTarget.getUri(), wae);
                throw wae;
            }
        }
        throw new NetworkServicesException("Could not connect/retrieve " + url + " from network after 3 retries.", lastException);
    }

    @Timed
    private <T, P> Optional<T> getInternal(final String path, final MultivaluedMap<String, P> params, final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(path, params);
        Exception lastException = null;
        for (int i = 0; i < 3; i++) {
            try {
                final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
                return Optional.ofNullable(function.apply(preparedRequest));
            } catch (ProcessingException pe) {
                if (pe.getCause() instanceof SocketTimeoutException) {
                    log.warn("SocketTimeOutException occurred while calling GET to service: {}: {}", webTarget.getUri(), pe.getMessage());
                } else {
                    log.warn("ProcessingException occurred while calling GET to service: {}: {}", webTarget.getUri(), pe.getMessage());
                }
                lastException = pe;
            } catch (NotAuthorizedException nae) {
                if (i > 1) {
                    log.warn("NotAuthorizedException occurred while calling GET to service: {}: {}", webTarget.getUri(), nae.getMessage());
                }
                authClient.newToken();
            } catch (ServerErrorException see) {
                log.warn("ServerErrorException occurred while calling GET to service: {}: {}", webTarget.getUri(), see.getMessage());
                lastException = see;
            } catch (NotFoundException nfe) {
                log.warn("NotFoundException occurred while calling GET to service: {}: {}", webTarget.getUri(), nfe.getMessage());
                return Optional.empty();
            } catch (WebApplicationException wae) {
                log.warn("WebApplicationException occurred while calling GET to service: {}: {}", webTarget.getUri(), wae.getMessage());
                throw wae;
            }
        }
        throw new NetworkServicesException("Could not connect/retrieve " + path + " from network after 3 retries.", lastException);
    }

    Invocation.Builder prepareAuthenticatedRequest(final WebTarget webTarget) {
        Token token = authClient.getToken();
        if (token == null || !token.isValid()) {
            authClient.newToken();
            token = authClient.getToken();
        }
        return webTarget.request()
                .header("Authorization", token.getTokenType() + " " + token.getAccessToken())
                .accept(APPLICATION_JSON);
    }

    <P> WebTarget prepareWebTarget(final String url, final MultivaluedMap<String, P> params) {
        WebTarget target = client.target(url);
        if (params != null) {
            for (Map.Entry<String, List<P>> entry : params.entrySet()) {
                String key = entry.getKey();
                List<P> values = entry.getValue();
                if (key == null || values == null || values.isEmpty()) {
                    continue;
                }
                if (values.size() == 1) {
                    target = target.queryParam(key, values.get(0));
                } else {
                    for (P value : values) {
                        target = target.queryParam(key, value);
                    }
                }
            }
        }
        return target;
    }
}
