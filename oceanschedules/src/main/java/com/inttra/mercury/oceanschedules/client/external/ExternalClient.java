package com.inttra.mercury.oceanschedules.client.external;

import com.amazonaws.util.IOUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_DESTINATION_UNLOC_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_ORIGIN_UNLOC_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.MDC_TAG_ID;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;
import static com.inttra.mercury.oceanschedules.util.SharedUtil.getValueFromMap;

/**
 * Provides access to external API
 * Assumed to be carrier integration, to get Ocean Schedules
 * T - carrier response type
 */
@Slf4j
public abstract class ExternalClient<T> extends CommonClient implements ExternalClientInterface {
    private final ObjectMapper objectMapper = new ObjectMapper();
    protected final ExternalServiceDefinition externalServiceDefinition;
    protected final ElasticSearchClient elasticSearchClient;
    protected final MultivaluedMap<String, Object> defaultHeaders = new MultivaluedHashMap<>();
    protected final MultivaluedMap<String, Object> defaultQueryParams = new MultivaluedHashMap<>();
    private ExternalApi<T> externalApi;


    public ExternalClient(ExternalServiceDefinition externalServiceDefinition,
                          Client client,
                          ElasticSearchClient elasticSearchClient) {
        super(client);
        this.externalServiceDefinition = externalServiceDefinition;
        this.elasticSearchClient = elasticSearchClient;
        setDefaultMultivaluedMaps();
        externalApi = buildRequestApi();
    }

    /**
     * Get external service defintion
     * @return ExternalServiceDefinition
     */
    public ExternalServiceDefinition getExternalServiceDefinition() {
        return externalServiceDefinition;
    }

    /**
     * Create INTTRA Schedules (port-pairs) from response type T from external API defined in ExternalServiceDefinition
     * - Create a list of requests, one request for each carrier, origin port and destination port
     * - Maps input query parameters to api specific request parameters
     * - Call external APi to get response
     * - If response is not null, map api response T to INTTRA Schedules
     * - If response is null, calls ElasticSearch API for results
     * @param inputQueryParams Resolved user requested search parameters, submitted to OS Search API
     * @return List of INTTRA Schedules (port-pairs)
     */
    @Override
    public List<InttraSchedule> getSchedules(Map<String, Object> inputQueryParams) {
        List<Map<String, Object>> requests = buildRequests(inputQueryParams);
        return processRequests(requests, getResponseType());
    }

    /**
     * User requested search may contain more than one carrier, origin port and destination port
     * The unique combinations of each of the three elements represents a single request to the carrier
     * This method creates the list of individual requests to be submitted to the external api
     * @param inputQueryParams User requested search criteria
     * @return List of requests to be submitted to the external api
     */
    private List<Map<String, Object>> buildRequests(Map<String, Object> inputQueryParams) {
        List<Map<String, Object>> requests = new ArrayList<>();
        String requestedScac = getValueFromMap(SCACS, inputQueryParams);
        Set<String> originPorts = getValueFromMap(ENRICH_ORIGIN_UNLOC_SET, inputQueryParams);
        Set<String> destPorts = getValueFromMap(ENRICH_DESTINATION_UNLOC_SET, inputQueryParams);
        for (String originPort : originPorts) {
            for (String destPort : destPorts) {
                Map<String, Object> copiedUserQueryParams = new HashMap<>(inputQueryParams);
                copiedUserQueryParams.put(SCACS, requestedScac);
                copiedUserQueryParams.put(ORIGIN_PORT, originPort);
                copiedUserQueryParams.put(DESTINATION_PORT, destPort);
                requests.add(copiedUserQueryParams);
            }
        }
        return requests;
    }

    /**
     * Make an External API call to get Carrier Schedules of type T for each request in the requests list
     * If call fails, default to Elastic Search
     * @param requests List of requests based on user input from OS Search API
     * @return List of INTTRA schedules, either provided by carrier or by ES (on failure)
     */
    private List<InttraSchedule> processRequests(List<Map<String, Object>> requests, GenericType<T> responseType) {
        final Map<String, String> contextMap = MDC.getCopyOfContextMap();
        final AtomicLong counter = new AtomicLong();
        final String mdcTagIdValue = MDC.get(MDC_TAG_ID);
        return requests.parallelStream()
                .map(request -> {
                    MDC.setContextMap(contextMap);
                    String id = mdcTagIdValue + " - " + counter.incrementAndGet();
                    MDC.put(MDC_TAG_ID, id);
                    T carrierResponse = getCarrierResponse(request, responseType);
                    List<InttraSchedule> schedules = null;
                    if (carrierResponse != null) {
                        schedules = mapCarrierResponseToSchedules(carrierResponse);
                    } else {
                        schedules = elasticSearchClient.getSchedulesForExternalApiFailure(request);
                    }

                    MDC.setContextMap(contextMap);
                    MDC.put(MDC_TAG_ID, mdcTagIdValue);
                    return schedules;
                })
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    protected T getCarrierResponse(Map<String, Object> requestQueryParams, GenericType<T> responseType) {
        MultivaluedMap<String, Object> carrierQueryParams = mapInputQueryParamsToCarrierRequestQueryParams(requestQueryParams);
        MultivaluedMap<String, Object> mergedCarrierQueryParams = combineCarrierAndRequestedParams(carrierQueryParams);
        try {
            return externalApi.apply(
                    externalServiceDefinition.getUri(),
                    mergedCarrierQueryParams,
                    externalServiceDefinition.getRetry(),
                    defaultHeaders,
                    responseType);
        } catch (CommonClientException e) {
            log.error("{}, cause; {}", e.getMessage(), e.getCause().getMessage());
        }
        return null;
    }

    protected MultivaluedMap<String, Object> combineCarrierAndRequestedParams(MultivaluedMap<String, Object> requestedQueryParams) {
        MultivaluedMap<String, Object> queryParams = new MultivaluedHashMap<>();
        mergeMultivaluedMap(defaultQueryParams, queryParams);
        mergeMultivaluedMap(requestedQueryParams, queryParams);
        return queryParams;
    }

    private void mergeMultivaluedMap(MultivaluedMap<String, Object> source, MultivaluedMap<String, Object> destination) {
        if (source != null && destination != null) {
            for (Map.Entry<String, List<Object>> entry : source.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && entry.getValue().size() > 0) {
                    destination.addAll(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    private ExternalApi<T>  buildRequestApi() {
        String method = externalServiceDefinition.getMethod();
        if (HttpMethod.GET.equalsIgnoreCase(method)) {
            return (url, params, retries, headers, response) ->
                    get(url, params, retries, headers, response);
        } else if (HttpMethod.POST.equalsIgnoreCase(method)) {
            return (url, payload, retries, headers, response) ->
                    post(url, payload, retries, headers, response);
        } else {
            throw new IllegalArgumentException(String.format("Invalid method type %s was given for External Service Config %s", method, externalServiceDefinition.getName()));
        }
    }

    private void setDefaultMultivaluedMaps() {
        setDefaultQueryParams();
        setDefaultHeaders();
    }

    private void setDefaultQueryParams() {
        copyMapToMultivaluedMap(externalServiceDefinition.getQueryParams(), defaultQueryParams);
    }

    private void setDefaultHeaders() {
        copyMapToMultivaluedMap(externalServiceDefinition.getHeaders(), defaultHeaders);
    }

    private void copyMapToMultivaluedMap(Map<String, ?> source, MultivaluedMap<String, Object> destination ) {
        if (source != null) {
            for (Map.Entry<String, ?> entry : source.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null) {
                    destination.add(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    @Override
    protected <T> T handleRequestAndResponse(final WebTarget webTarget,
                                             final String method,
                                             final int retries,
                                             final MultivaluedMap<String, Object> headers,
                                             final Function<Invocation.Builder, T> function,
                                             final long startTime) {
        Exception lastException = null;
        for (int i = 0; i < retries; i++) {
            final Invocation.Builder request = prepareRequest(webTarget, headers);
            try {
                T response = function.apply(request);
                long durationInMillis = System.currentTimeMillis() - startTime;
                log.info("{} request made to {} took {} ms, with response of {}", method, webTarget.getUri().toString(), durationInMillis , response.toString());
                return response;
            } catch (Exception e) {
                log.error(buildWebAppError(e, method, webTarget));
                return null;
            }
        }
        throw new CommonClientException(String.format("Error calling %s after %s retries.", webTarget.getUri().toString(), retries), lastException);
    }

    private String buildWebAppError(Exception webAppError,
                                    String method,
                                    WebTarget webTarget) {
        String errormessage = webAppError.getMessage() +
                " while making a " +
                method +
                " request to " +
                webTarget.getUri().toString();
        if (webAppError instanceof WebApplicationException) {
            errormessage += getResponsePayload((WebApplicationException)webAppError);
        }
        return errormessage;
    }

    private String getResponsePayload(WebApplicationException webAppError) {
        Response response = webAppError.getResponse();
        String payloadMessage = "";
        if (response != null && response.getEntity() != null) {
            if (response.getEntity() instanceof InputStream) {
                try {
                    payloadMessage = " with error response " + IOUtils.toString((InputStream) response.getEntity());
                } catch (IOException e) {
                    log.warn("Could not read response.getEntity() as an InputStream: {}", response.getEntity());
                }
            } else {
                payloadMessage = " with error response " + response.readEntity(String.class);
            }
        }
        return payloadMessage;
    }

    /**
     * Map query parameters received by INTTRA's OS API into
     * Carrier specific request query parameters
     * @param inputQueryParam - Request parameters received by INTTRA's OS API
     * @return Request parameters to be sent to Carrier API
     */
    protected abstract MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam);

    /**
     * Maps carrier API response of type T to Schedule object
     * @param carrierResponse List of port-pair responses for a request
     * @return List of Schedule objects to be returned to user
     */
    protected abstract List<InttraSchedule> mapCarrierResponseToSchedules(T carrierResponse);

    /**
     * Get GenericType T specific to this carrier API response
     */
    protected abstract GenericType<T> getResponseType();
}
