package com.inttra.mercury.booking.carrierspotrates.client;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.carrierspotrates.model.Offer;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import javax.ws.rs.NotAuthorizedException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.ServerErrorException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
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

@Singleton
@Slf4j
public class CarrierRatesClient {
    private final String SERVICE_KEY = "client";

    private final ServiceDefinition definition;
    private final Client client;
    private List<Offer> offers;

    @Inject
    public CarrierRatesClient(Client client,
                              @Named(SERVICE_KEY) ServiceDefinition definition) {
        this.client = client;
        this.definition = definition;
    }

    @ExternalCall(maxAttempts = 2)
    public List<Offer> getSpotRateOffersForInttraCompanyId(String inttraCompanyId) {
        /* Todo
        Build offers object
         */
        return offers;
    }

    public <T, P> Optional<T> get(final String url, final MultivaluedMap<String, P> params, final Class<T> response) {
        return getInternal(url, params, (request) -> request.get(response));
    }

    public <T, P> Optional<T> get(final String url, final MultivaluedMap<String, P> params, final GenericType<T> response) {
        return getInternal(url, params, (request) -> request.get(response));
    }

    @Timed
    private <T, P> Optional<T> getInternal(final String path,
                                           final MultivaluedMap<String, P> params,
                                           final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(path, params);
        Exception lastException = null;
        //retry
        for (int i = 0; i < 3; i++) {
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
        throw new RuntimeException("Could not connect to external api after 3 retries.", lastException);
    }

    private Invocation.Builder prepareAuthenticatedRequest(final WebTarget webTarget) {
        String token = "";
        /* Todo
            get one time token from param store
         */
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
