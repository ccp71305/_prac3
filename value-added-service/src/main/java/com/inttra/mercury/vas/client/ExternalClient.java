package com.inttra.mercury.vas.client;

import com.google.common.base.Charsets;
import com.google.common.io.CharStreams;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Slf4j
public class ExternalClient {
    private final Client client;

    @Inject
    public ExternalClient(Client client) {
        this.client = client;
    }

    /**
     * Configure HTTP client for requests to external API
     *
     * @param method      HTTP method
     * @param externalUrl URI identifying the resource
     * @param retries     Number of attempts for retryable failures
     * @param headers     Request headers
     * @param queryParams Request parameters
     * @param function    Function for invoking the request
     * @return Carrier response of specified genric type
     * @throws WebApplicationException - If the number of retryable failures are exceeded
     *                                 - If any unknown exception occurs
     */
    public <R> R makeApiCall(final String method,
                             final String externalUrl,
                             final int retries,
                             final MultivaluedMap<String, Object> headers,
                             final MultivaluedMap<String, String> queryParams,
                             final Function<Invocation.Builder, R> function) throws WebApplicationException {
        if (function == null) {
            log.error("Invocation.Builder function is required.");
            throw new WebApplicationException("Missing required function. Could not process request", Response.Status.INTERNAL_SERVER_ERROR);
        }
        if (retries < 1) {
            log.error("Retires must be greater than 0");
            throw new WebApplicationException("invalid retries", Response.Status.INTERNAL_SERVER_ERROR);
        }
        final WebTarget webTarget = createWebTargetWithParameters(externalUrl, queryParams);
        Exception lastException = null;
        for (int i = 0; i < retries; i++) {
            LocalDateTime startDateTime = LocalDateTime.now();
            final Invocation.Builder request = createRequest(webTarget, headers);
            try {
                return function.apply(request);
            } catch (WebApplicationException wae) {
                log.warn("Retryable error making a {} request to service: {} with error: {}, response: {}, Attempt # {}", method, webTarget.getUri().toASCIIString(), wae.getMessage(), convertFailedResponseToString(wae.getResponse().getEntity()), i + 1);
                lastException = wae;
            } catch (ProcessingException pe) {
                log.warn("Retryable error making a {} request to service: {} with error: {}, Attempt # {}", method, webTarget.getUri().toASCIIString(), pe.getMessage(), i + 1);
                lastException = pe;
            } catch (Exception e) {
                throw new WebApplicationException(String.format("Critical error making a %s request to service: %s", method, webTarget.getUri().toASCIIString()), e, Response.Status.INTERNAL_SERVER_ERROR);
            } finally {
                LocalDateTime endDateTime = LocalDateTime.now();
                log.debug("Request to {} took {} ms", externalUrl, ChronoUnit.MILLIS.between(startDateTime, endDateTime));
            }
        }
        throw new WebApplicationException(String.format("Error calling %s after %s retries.", webTarget.getUri().toASCIIString(), retries), lastException, Response.Status.INTERNAL_SERVER_ERROR);
    }

    /**
     * Creates a WebTarget with specified query parameters
     *
     * @param url    URI identifying the resource
     * @param params Query parameters for the URI, or null
     * @return WebTarget for given URI and specified query parameters (if any)
     */
    WebTarget createWebTargetWithParameters(final String url, final MultivaluedMap<String, String> params) {
        WebTarget target = client.target(url);
        if(params == null){
            return target;
        } 
        for (Map.Entry<String, List<String>> entry : params.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null && !entry.getValue().isEmpty()) {
                for (String value : entry.getValue()) {
                    target = target.queryParam(entry.getKey(), value);
                }
            }
        } 
        return target;
    }

    /**
     * Build a request to the targeted web resource.
     *
     * @param webTarget Targeted web resource
     * @param headers   Headers to be added to the request
     * @return A client request invocation builder.
     */
    Invocation.Builder createRequest(final WebTarget webTarget, final MultivaluedMap<String, Object> headers) {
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

    /**
     * Convenience method for mapping an Object (expected to be from a failed request) to a String
     * If the object is an instance of InputStream, reads InputStream to String using UTF-8 encoding
     *
     * @param obj Input object to be converted to a String
     * @return String representing the input Object
     */
    String convertFailedResponseToString(Object obj) {
        if (obj instanceof InputStream) {
            try {
                return CharStreams.toString(new InputStreamReader((InputStream) obj, Charsets.UTF_8));
            } catch (IOException e) {
                log.error("Error reading response from InputStream", e);
                return "<Error Reading Response>";
            }
        }
        return Objects.toString(obj, "<No Response>");
    }

}

