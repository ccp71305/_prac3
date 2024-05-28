package com.inttra.mercury.visibility.common.networkservices;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.networkservices.auth.AuthClient;
import com.inttra.mercury.visibility.common.networkservices.auth.Token;
import com.inttra.mercury.visibility.common.networkservices.exception.NetworkServicesException;
import lombok.extern.slf4j.Slf4j;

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
        return postInternal(url, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, U> T post(final String url, final U payload, final GenericType<T> response) {
        return postInternal(url, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public <T, P> Optional<T> get(final String url, final MultivaluedMap<String, P> params, final Class<T> response) {
        return getInternal(url, params, (request) -> request.get(response));
    }

    public <T, P> Optional<T> get(final String url, final MultivaluedMap<String, P> params, final GenericType<T> response) {
        return getInternal(url, params, (request) -> request.get(response));
    }

    @Timed
    private <T> T postInternal(final String url, final Function<Invocation.Builder, T> function) {
        //college retry
        final WebTarget webTarget = prepareWebTarget(url, null);
        final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
        Exception lastException = null;

        for (int i = 0; i < 3; i++) {
            try {
                T response = function.apply(preparedRequest);
                return response;
            } catch (ProcessingException pe) {
                if (pe.getCause() instanceof SocketTimeoutException) {
                    log.warn("SocketTimeOutException occurred while calling POST to following service: " + webTarget.getUri().toString() + ": " + pe.getMessage());
                } else {
                    //Retry for now.
                    log.warn("ProcessingException occurred while calling POST to following service: " + webTarget.getUri().toString() + ": " + pe.getMessage());
                }
                lastException = pe;
            } catch (NotAuthorizedException wae) {
                if (i > 1) {
                    //Log when more than 1 time. 
                    log.warn("NotAuthorizedException occurred while calling POST to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                }
                authClient.newToken();
            } catch (ServerErrorException wae) {
                log.warn("ServerErrorException occurred while calling POST to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                lastException = wae;
            } catch (NotFoundException wae) {
                log.warn("NotFoundException occurred while calling POST to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                lastException = wae;
            } catch (WebApplicationException wae) {
                log.warn("WebApplicationException occurred while calling POST to following service: " + webTarget.getUri().toString(), wae);
                throw wae;
            }
        }
        //exhausted retries throw InternalServer Exception.
        throw new NetworkServicesException("Could not connect / retrieve " + url  + " from network after 3 retries.", lastException);
    }

    @Timed
    private <T, P> Optional<T> getInternal(final String path,
                                 final MultivaluedMap<String, P> params,
                                 final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(path, params);
        Exception lastException = null;
        //college retry
        for (int i = 0; i < 3; i++) {
            try {
                final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
                T response = function.apply(preparedRequest);
                return Optional.ofNullable(response);
            } catch (ProcessingException pe) {
                if (pe.getCause() instanceof SocketTimeoutException) {
                    log.warn("SocketTimeOutException occurred while calling GET to following service: " + webTarget.getUri().toString() + ": " + pe.getMessage());
                } else {
                    //Retry for now.
                    log.warn("ProcessingException occurred while calling GET to following service: " + webTarget.getUri().toString() + ": " + pe.getMessage());
                }
                lastException = pe;
            } catch (NotAuthorizedException wae) {
                if (i > 1) {
                    //Log when more than 1 time. 
                    log.warn("NotAuthorizedException occurred while calling GET to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                }
                authClient.newToken();
            } catch (ServerErrorException wae) {
                log.warn("ServerErrorException occurred while calling GET to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                lastException = wae;
            } catch (NotFoundException wae) {
                log.warn("NotFoundException occurred while calling GET to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                return Optional.empty();
            } catch (WebApplicationException wae) {
                log.warn("WebApplicationException occurred while calling GET to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                throw wae;
            }
        }
        //exhausted retries throw InternalServer Exception.
        throw new NetworkServicesException("Could not connect / retrieve " + path  + " from network after 3 retries.", lastException);
    }

    private Invocation.Builder prepareAuthenticatedRequest(final WebTarget webTarget) {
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
