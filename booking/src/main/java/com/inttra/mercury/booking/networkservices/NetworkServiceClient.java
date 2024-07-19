package com.inttra.mercury.booking.networkservices;

import com.codahale.metrics.annotation.Timed;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.google.inject.Inject;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.networkservices.auth.AuthClient;
import com.inttra.mercury.booking.networkservices.auth.Token;
import com.inttra.mercury.booking.util.CappedExponentialBackOff;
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
    
    private final BookingConfig config;

    private final static int MAX_RETRIES = 3; 
    
    private final static int CAP_DELAY = 12000;  
    
    private final static int BASE_DELAY = 200;  

    @Inject
    public NetworkServiceClient(Client client, AuthClient authClient, BookingConfig config) {
        this.client = client;
        this.authClient = authClient;
        this.config = config;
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
        throw new InternalException("Could not connect / retrieve " + url  + " from network after 3 retries.", null, null);
    }

    @Timed
    private <T, P> Optional<T> getInternal(final String path,
                                 final MultivaluedMap<String, P> params,
                                 final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(path, params);
        Exception lastException = null;
        
        int maxRetries = MAX_RETRIES;
        int maxDelay = CAP_DELAY;
        int baseDelay = BASE_DELAY;

        if(config != null){
           maxRetries = config.getMaxRetries(); 
           maxDelay = config.getMaxDelay();
           baseDelay = config.getBaseDelay();
        }
        
        for (int i = 0; i <= maxRetries; i++) {
            try {
                final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
                T response = function.apply(preparedRequest);
                return Optional.ofNullable(response);
                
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
                return Optional.empty();
                
            } catch (WebApplicationException wae) {
                log.error("WebApplicationException occurred while calling GET to following service: " + webTarget.getUri().toString(), wae);
                throw wae;
                
            } catch(UncheckedExecutionException ue) {
                log.info("UncheckedExecutionException caught when calling Network Service API. Root cause : {}", ue.getCause());
                Throwable cause = ue.getCause(); 
                if(cause instanceof ServerErrorException) {
                    lastException = (Exception) cause;
                    log.info("UncheckedExecutionException thrown from Guave Cache had root cause as ServerErrorException. Message = {}", cause.getMessage());
                }
            }
            CappedExponentialBackOff.backoffWithJitter(i, maxRetries, maxDelay, baseDelay);
        }

        //exhausted retries throw InternalServer Exception.
        throw new InternalException("Could not connect / retrieve " + path  + " from network after " +maxRetries + " retries.", lastException, null);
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
