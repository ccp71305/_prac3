package com.inttra.mercury.rates.common;


import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Charsets;
import com.google.common.io.CharStreams;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.client.ClientProperties;

import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

/**
 * Sends request to an external (non-INTTRA) API Can use either a GET or POST request
 */
@Slf4j
public class ExternalClient {
    private final Client client;

    @Inject
    public ExternalClient(Client client) {
        this.client = client;
    }

    public void setConnectionTimeout(int connectionTimeout) {
        this.client.property(ClientProperties.CONNECT_TIMEOUT, connectionTimeout);
    }

    public void setReadTimeout(int readTimeout) {
        this.client.property(ClientProperties.READ_TIMEOUT, readTimeout);
    }

    public <T> ExternalRequest<T> createRequest(String method) {
        if (HttpMethod.GET.equalsIgnoreCase(method)) {
            return this::get;
        } else if (HttpMethod.POST.equalsIgnoreCase(method)) {
            return this::post;
        } else {
            throw new IllegalArgumentException(String.format("Invalid method type %s", method));
        }
    }

    /**
     * Makes a GET request to an external (non-INTTRA) api
     * @param url Endpoint of resource
     * @param params Request parameters to be included in the request
     * @param headers HTTP Header values to be included in the request
     * @param retries Number of retires
     * @param response Response type
     * @param <T> Defines type of response to be returned from the request
     * @param <P> Defined type of parameters to be included in the request
     * @return Response from GET Request, of type <T>
     */
    public <T, P> T get(final String url,
                        final MultivaluedMap<String, P> params,
                        final MultivaluedMap<String, Object> headers,
                        final int retries,
                        final GenericType<T> response) {
        return sendRequest(HttpMethod.GET, url, params, headers, retries, (request) -> request.get(response));
    }

    /**
     * Makes a POST request to an external (non-INTTRA) api
     * A BODY is not included in this request
     * @param url Endpoint of resource
     * @param params Request parameters to be included in the request
     * @param headers HTTP Header values to be included in the request
     * @param retries Number of retires
     * @param response Response type
     * @param <T> Defines type of response to be returned from the request
     * @param <P> Defined type of parameters to be included in the request
     * @return Response from GET Request, of type <T>
     */
    public <T, P> T post(final String url,
                         final MultivaluedMap<String, P> params,
                         final MultivaluedMap<String, Object> headers,
                         final int retries,
                         final GenericType<T> response) {
        return sendRequest(HttpMethod.POST, url, params, headers, retries, (request) -> request.post(null, response));
    }

    @Timed
    private <T, P> T sendRequest(final String method,
                                 final String url,
                                 final MultivaluedMap<String, P> params,
                                 final MultivaluedMap<String, Object> headers,
                                 int retries,
                                 final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = createWebTargetWithParameters(url, params);
        
        if(webTarget != null && webTarget.getUri() != null) {
            log.info("External service URI called including params is {}",webTarget.getUri().toString());
        }
        
        Exception lastException = null;
        for (int i = 0; i < retries; i++) {
            final Invocation.Builder request = createRequest(webTarget, headers);
            try {
                return function.apply(request);
            } catch (WebApplicationException wae) {
                log.warn("Retryable error making a {} request to service: {} with error: {}, response: {}, Attempt # {}", method, webTarget.getUri().toString(), wae.getMessage(), convertFailedResponseToString(wae.getResponse().getEntity()), i+1);
                lastException = wae;
            } catch (ProcessingException pe) {
                log.warn("Retryable error making a {} request to service: {} with error: {}, Attempt # {}", method, webTarget.getUri().toString(), pe.getMessage(), i+1);
                lastException = pe;
            } catch (Exception e) {
                throw new WebApplicationException(String.format("Critical error making a %s request to service: %s", method, webTarget.getUri().toString()), e);
            }
        }
        throw new WebApplicationException(String.format("Error calling %s after %s retries.", webTarget.getUri().toString(), retries), lastException);
    }

    private <P> WebTarget createWebTargetWithParameters(final String url, final MultivaluedMap<String, P> params) {
        log.info("External service url being called = {}", url);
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

    private Invocation.Builder createRequest(final WebTarget webTarget, final MultivaluedMap<String, Object> headers) {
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

    private String convertFailedResponseToString(Object obj) {
        if (obj instanceof InputStream) {
            try {
                return CharStreams.toString(new InputStreamReader((InputStream) obj, Charsets.UTF_8));
            } catch (IOException e) {
                // do nothing
            }
        }
        return obj.toString();
    }

}
