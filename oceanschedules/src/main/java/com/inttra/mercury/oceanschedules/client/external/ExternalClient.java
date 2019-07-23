package com.inttra.mercury.oceanschedules.client.external;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.NotAuthorizedException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_DESTINATION_UNLOC_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_ORIGIN_UNLOC_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_SCAC_CODE_SET;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;
import static com.inttra.mercury.oceanschedules.util.SharedUtil.getValueFromMap;

/**
 * Provides access to external API
 * Assumed to be carrier integration, to get Ocean Schedules
 * U - payload type for POST requests
 * T - carrier response type
 */
@Slf4j
public abstract class ExternalClient<U, T> extends CommonClient implements ExternalClientInterface {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final TypeReference payloadTypeReference = new TypeReference<U>() {};
    protected final ExternalServiceDefinition externalServiceDefinition;
    protected final ElasticSearchClient elasticSearchClient;
    protected final MultivaluedMap<String, Object> defaultHeaders = new MultivaluedHashMap<>();
    protected final MultivaluedMap<String, Object> defaultQueryParams = new MultivaluedHashMap<>();
    private ExternalApi<U, T> externalApi;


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
        List<String> myScacs = externalServiceDefinition.getScacs();
        Set<String> requestedScacs = getValueFromMap(ENRICH_SCAC_CODE_SET, inputQueryParams);
        Set<String> originPorts = getValueFromMap(ENRICH_ORIGIN_UNLOC_SET, inputQueryParams);
        Set<String> destPorts = getValueFromMap(ENRICH_DESTINATION_UNLOC_SET, inputQueryParams);
        for (String scac : myScacs) {
            if (requestedScacs.contains(scac)) {
                for (String originPort : originPorts) {
                    for (String destPort : destPorts) {
                        Map<String, Object> copiedUserQueryParams = new HashMap<>(inputQueryParams);
                        copiedUserQueryParams.put(SCACS, scac);
                        copiedUserQueryParams.put(ORIGIN_PORT, originPort);
                        copiedUserQueryParams.put(DESTINATION_PORT, destPort);
                        requests.add(copiedUserQueryParams);
                    }
                }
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
        return requests.parallelStream()
                .peek(scac->{
                    MDC.setContextMap(contextMap);
                })
                .map(request -> {
                    T carrierResponse = getCarrierResponse(request, responseType);
                    if (carrierResponse != null) {
                        return mapCarrierResponseToSchedules(carrierResponse);
                    } else {
                        return elasticSearchClient.getSchedulesForExternalApiFailure(request);
                    }
                })
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    protected T getCarrierResponse(Map<String, Object> requestQueryParams, GenericType<T> responseType) {
        U payload = null;
        MultivaluedMap<String, Object> carrierQueryParams = mapInputQueryParamsToCarrierRequestQueryParams(requestQueryParams);

        if (HttpMethod.POST.equalsIgnoreCase(externalServiceDefinition.getMethod())) {
            payload = convertCarrierRequestMapToPayload(carrierQueryParams);
            carrierQueryParams = new MultivaluedHashMap<>();
        }

        MultivaluedMap<String, Object> mergedCarrierQueryParams = combineCarrierAndRequestedParams(carrierQueryParams);
        try {
            return externalApi.apply(
                    externalServiceDefinition.getUri(),
                    mergedCarrierQueryParams,
                    payload,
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

    private ExternalApi<U, T>  buildRequestApi() {
        if (HttpMethod.GET.equalsIgnoreCase(externalServiceDefinition.getMethod())) {
            return (url, params, payload, retries, headers, response) ->
                    get(url, params, retries, headers, response);
        }
        return (url, params, payload, retries, headers, response) ->
                post(url, payload, retries, headers, response);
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
            } catch (NotAuthorizedException | NotFoundException wae) {
                lastException = wae;
                log.warn(RETRY_ERROR_MESSAGE, wae.getClass().getName(), method, webTarget.getUri().toString(), wae.getMessage(), wae.getResponse().getEntity());
            } catch (WebApplicationException wae) {
                log.error(buildWebAppError(wae, method, webTarget));
                return null;
            }
        }
        throw new CommonClientException(String.format("Error calling %s after %s retries.", webTarget.getUri().toString(), retries), lastException);
    }

    private String buildWebAppError(WebApplicationException webAppError,
                                    String method,
                                    WebTarget webTarget) {
        return webAppError.getMessage() +
                " while making a " +
                method +
                " request to " +
                webTarget.getUri().toString() +
                getResponsePayload(webAppError);
    }

    private String getResponsePayload(WebApplicationException webAppError) {
        Response response = webAppError.getResponse();
        String payloadMessage = "";
        if (response != null && response.getEntity() != null) {
            payloadMessage = " with error response " + response.readEntity(String.class);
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
     * Convert carrier specific request query parameters in a map to an Carrier specific payload object
     * @param carrierRequestQueryParams - MultivaluedMap containing carrier specific request parameters
     * @return Carreir request payload of type U
     */
    protected U convertCarrierRequestMapToPayload(MultivaluedMap<String, Object> carrierRequestQueryParams) {
        Map<String, Object> carrierRequestMap = new HashMap<>();
        for (String key: carrierRequestQueryParams.keySet()) {
            carrierRequestMap.put(key, carrierRequestQueryParams.getFirst(key));
        }
        return objectMapper.convertValue(carrierRequestMap, payloadTypeReference );
    }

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
