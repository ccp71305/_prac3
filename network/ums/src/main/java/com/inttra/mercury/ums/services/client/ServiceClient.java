package com.inttra.mercury.ums.services.client;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.client.ClientProperties;

import javax.inject.Inject;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.ServerErrorException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
import java.net.SocketTimeoutException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import static javax.ws.rs.core.MediaType.APPLICATION_JSON;

/**
 * Service client. Helper class to make rest api calls.
 */
@Slf4j
public class ServiceClient {
    private static final String AUTHORIZATION_STR = "Authorization";
    private final Client client;
    private static final int READ_TIMEOUT_MILLISECONDS = 5000;

    @Inject
    public ServiceClient(Client client) {
        this.client = client;
        this.client.property(ClientProperties.READ_TIMEOUT, READ_TIMEOUT_MILLISECONDS); // Set the timeout property to 5sec
    }

    /**
     * REST API POST
     * @param token
     * @param url
     * @param payload
     * @param response
     * @param <T>
     * @param <U>
     * @return
     */
    public  <T, U> T post(final String token, final String url, final U payload, final Class<T> response) {
        return postInternal(token, url, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    /**
     * REST API POST
     * @param token
     * @param url
     * @param payload
     * @param response
     * @param <T>
     * @param <U>
     * @return
     */
    public  <T, U> T post(final String token, final String url, final U payload, final GenericType<T> response) {
        return postInternal(token, url, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON), response));
    }

    public void post(final String token, final String url, final Object payload) {
        postInternal(token, url, (request) -> request.post(Entity.entity(payload, APPLICATION_JSON)));
    }

    /**
     * REST API GET
     * @param token
     * @param url
     * @param params
     * @param response
     * @param <T>
     * @param <P>
     * @return
     */
    public  <T, P> Optional<T> get(final String token, final String url, final MultivaluedMap<String, P> params, final Class<T> response) {
        return getInternal(token, url, params, (request) -> request.get(response));
    }

    /**
     * REST API GET
     * @param token
     * @param url
     * @param params
     * @param response
     * @param <T>
     * @param <P>
     * @return
     */
    public  <T, P> Optional<T> get(final String token, final String url, final MultivaluedMap<String, P> params, final GenericType<T> response) {
        return getInternal(token, url, params, (request) -> request.get(response));
    }


    /*
     Add headers to WebTarget
     */
    private Invocation.Builder prepareAuthenticatedRequest(final WebTarget webTarget, String token) {
        if(Strings.isNullOrEmpty(token)) {
            throw new RuntimeException("Token is missing");
        }
        return webTarget
                .request()
                .header(AUTHORIZATION_STR, " " + token)
                .accept(APPLICATION_JSON);
    }

    /*
    Create webtarget object and add query params(if any)
     */
    private <P> WebTarget prepareWebTarget(final String url,
                                           final MultivaluedMap<String, P> params) {
        WebTarget target = client.target(url);
        if (params != null) {
            for (Map.Entry<String, List<P>> entry : params.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && !entry.getValue().isEmpty()) {
                    for (P value : entry.getValue()) {
                        target = target.queryParam(entry.getKey(), value);
                    }
                }
            }
        }
        return target;
    }

    /*
    Rest API Call  GET
     */
    @Timed
    private <T, P> Optional<T> getInternal(final String token, final String path,
                                           final MultivaluedMap<String, P> params,
                                           final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(path, params);
        final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget, token);
        Exception lastException = null;
        for (int i = 0; i < 3; i++) {
            try {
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
            } catch (ServerErrorException wae) {
                log.info("ServerErrorException occurred while calling GET  to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                lastException = wae;
            } catch (NotFoundException wae) {
                log.info("NotFoundException occurred while calling GET to following service: " + webTarget.getUri().toString() + ": " + wae.getMessage());
                return Optional.empty();
            } catch (WebApplicationException wae) {
                log.error("WebApplicationException occurred while calling GET to following service: " + webTarget.getUri().toString(), wae);
                throw wae;
            }
        }

        //exhausted retries throw InternalServer Exception.
        throw new RuntimeException("Could not connect / retrieve " + path  + " from network after 3 retries.", lastException);
    }

    /*
    Rest API Call POST
     */
    @Timed
    private <T> T postInternal(final String token, final String url, final Function<Invocation.Builder, T> function) {
        //college retry
        final WebTarget webTarget = prepareWebTarget(url, null);
        final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget, token);
        Exception lastException = null;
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
        throw new RuntimeException("Could not connect / retrieve " + url  + " from network after 3 retries.for service : ", lastException);
    }

}
