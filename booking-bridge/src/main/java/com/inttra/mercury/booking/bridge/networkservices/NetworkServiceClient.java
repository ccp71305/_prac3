package com.inttra.mercury.booking.bridge.networkservices;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.exceptions.InternalException;
import com.inttra.mercury.booking.bridge.networkservices.auth.AuthClient;
import com.inttra.mercury.booking.bridge.networkservices.auth.Token;
import com.inttra.mercury.booking.bridge.networkservices.exception.NetworkServicesException;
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
    
    private final BookingBridgeConfig config;

    private final static int MAX_RETRIES = 3; 
    
    private final static int CAP_DELAY = 12000;  
    
    private final static int BASE_DELAY = 200;  

    @Inject
    public NetworkServiceClient(Client client, AuthClient authClient, BookingBridgeConfig config) {
        this.client = client;
        this.authClient = authClient;
        this.config = config;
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
        Exception lastException;

        for (int i = 0; i < 3; i++) {
            try {
                T response = function.apply(preparedRequest);
                return response;
            } catch (ProcessingException pe) {
                if (pe.getCause() instanceof SocketTimeoutException) {
                    log.info("SocketTimeOutException occurred while calling GET  to following service: " + webTarget.getUri().toString() + ": " + pe.getMessage());
                } else {
                    //Retry for now.
                    log.error("ProcessingException occurred while calling GET  to following service: " + webTarget.getUri().toString() + ": " + pe.getMessage());
                }
                lastException = pe;
            } catch (NotAuthorizedException wae) {
                if (i > 1) {
                    //Log when more than 1 time. 
                    log.info("NotAuthorizedException occurred while calling GET  to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                }
                authClient.newToken();
            } catch (ServerErrorException wae) {
                log.info("ServerErrorException occurred while calling GET  to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                lastException = wae;
            } catch (NotFoundException wae) {
                log.info("NotFoundException occurred while calling GET to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                lastException = wae;
            } catch (WebApplicationException wae) {
                log.error("WebApplicationException occurred while calling GET to following service: " + webTarget.getUri().toString(), wae);
                throw wae;
            }
        }


        //exhausted retries throw InternalServer Exception.
        throw new InternalException("Could not connect / retrieve " + url  + " from network after 3 retries.");
    }


    private <T> T putInternal(final String url, final Function<Invocation.Builder, T> function) {
        long start = System.currentTimeMillis();
        final WebTarget webTarget = prepareWebTarget(url, null);
        int retry = 0;
        while (retry < MAX_RETRIES) {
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
        throw new WebApplicationException(String.format("Failed network service put after %d retries", MAX_RETRIES));
    }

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
}
