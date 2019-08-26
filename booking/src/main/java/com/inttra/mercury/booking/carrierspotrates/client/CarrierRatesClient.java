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
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.net.SocketTimeoutException;
import java.util.Collections;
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

    @Inject
    public CarrierRatesClient(Client client,
                              @Named(SERVICE_KEY) ServiceDefinition definition) {
        this.client = client;
        this.definition = definition;
    }

    public List<Offer> getSpotRateOffersForInttraCompanyId(String inttraCompanyId, final Map<String, String> params) {
        String serviceUri = definition.getUri() + "/" + (inttraCompanyId != null ? ("/" + inttraCompanyId) : "");

        Optional<List<Offer>> offers = get(serviceUri, params, new GenericType<List<Offer>>(){});
        return offers.orElse(Collections.emptyList());
    }

    public <T> Optional<T> get(final String url, final Map<String, String> params, final GenericType<T> response) {
        return getInternal(url, params, (request) -> request.get(response));
    }

    @Timed
    private <T> Optional<T> getInternal(final String path,
                                           final Map<String, String> params,
                                           final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(path, params);
        //retry
        int i = 0;
        while (i < 3) {
            try {
                final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
                T response = function.apply(preparedRequest);
                return Optional.ofNullable(response);
            } catch (WebApplicationException wae) {
                log.warn("Retrying GET call to following service: " + webTarget.getUri().toString());
                i++;
                if (i == 3) {
                    log.error("WebApplicationException occurred while calling GET to following service: " + webTarget.getUri().toString(), wae);
                    throw wae;
                }
            }
        }

        //exhausted retries throw Runtime Exception.
        throw new RuntimeException("Could not connect to external api after 3 retries. API url: " + webTarget.getUri().toString());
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

    private WebTarget prepareWebTarget(final String url,
                                           final Map<String, String> params) {
        WebTarget target = client.target(url);

        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                target = target.queryParam(entry.getKey(), entry.getValue());
            }
        }
        return target;
    }

}
