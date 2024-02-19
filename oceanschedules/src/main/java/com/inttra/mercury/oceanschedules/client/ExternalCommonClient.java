package com.inttra.mercury.oceanschedules.client;

import com.google.inject.Inject;
import com.inttra.mercury.log.MercuryRequestConsoleLogAppender;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Map;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Slf4j
public abstract class ExternalCommonClient {
    protected static final String API_ERROR_MESSAGE = "Failed request: ({}), making a {} request to service: {} with error: {}, response: {}";
    protected static final String RETRY_ERROR_MESSAGE = "Retryable error: ({}), making a {} request to service: {} with error: {}, response: {}";
    protected static final String CRITICAL_ERROR_MESSAGE = "Critical error: ({}), making a {} request to service: {} with error: {}";
    private static final MercuryRequestConsoleLogAppender messageBuilder = new MercuryRequestConsoleLogAppender();
    private final Client client;

    @Inject
    public ExternalCommonClient(Client client) {
        this.client = client;
    }

    public <T, P> T post(final String url, final MultivaluedMap<String, P> payload, final int retries, final MultivaluedMap<String, Object> headers,  final GenericType<T> responseType,Map<String,Object> carrierResponseHeaders) {
        return makeRequest(url, HttpMethod.POST, null,payload, retries, headers, responseType, carrierResponseHeaders);
    }

    public <T, P> T get(final String url, final MultivaluedMap<String, P> params, final int retries, final MultivaluedMap<String, Object> headers,  final GenericType<T> responseType,Map<String,Object> carrierResponseHeaders) {
        return makeRequest(url, HttpMethod.GET, params, null,retries, headers,responseType, carrierResponseHeaders);
    }

    private <T, P> T makeRequest(String url, String method, MultivaluedMap<String,P> params, MultivaluedMap<String, P> payload, int retries, MultivaluedMap<String, Object> headers, GenericType<T> responseType, Map<String, Object> carrierResponseHeaders) {
        long startTime = System.currentTimeMillis();
        final WebTarget webTarget = prepareWebTarget(url, params);
        return handleRequestAndResponse(webTarget, method, retries, headers, payload, responseType, startTime,carrierResponseHeaders);

    }

    private <P> WebTarget prepareWebTarget(final String url,
                                           final MultivaluedMap<String, P> params) {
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

    protected Invocation.Builder prepareRequest(final WebTarget webTarget,
                                                final MultivaluedMap<String, Object> headers) {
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

    protected abstract <T, P> T handleRequestAndResponse(final WebTarget webTarget,
                                                      final String method,
                                                      final int retries,
                                                      final MultivaluedMap<String, Object> headers,
                                                      MultivaluedMap<String, P> payload,
                                                      final GenericType<T> responseType,
                                                      final long startTime, Map<String, Object> carrierResponseHeaders);

}

