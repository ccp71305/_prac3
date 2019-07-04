package com.inttra.mercury.oceanschedules.client.external;

import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchEnrichmentFields;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchOptionalCriteria;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Provides access to external API
 * Assumed to be carrier integration, to get Ocean Schedules
 */
@Slf4j
public abstract class ExternalClient implements ExternalClientInterface<List<LinkedHashMap<String, Object>>> {
    //Keys for enriched request data
    private static final String ENRICH_API_CARRIER_MAP = ScheduleSearchEnrichmentFields.API_CARRIER_MAP.getAttribute();
    private static final String ENRICH_ORIGIN_LOC_SET = ScheduleSearchEnrichmentFields.ORIGIN_UNLOC_SET.getAttribute();
    private static final String ENRICH_DESTINATION_LOC_SET = ScheduleSearchEnrichmentFields.DESTINATION_UNLOC_SET.getAttribute();
    //Keys for api request
    private static final String ORIGIN_PORT = ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute();
    private static final String DESTINATION_PORT = ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute();
    private static final String SCACS = ScheduleSearchOptionalCriteria.SCACS.getAttribute();

    private final GenericType<List<LinkedHashMap<String, Object>>> LIST_OF_MAP_TYPE = new GenericType<List<LinkedHashMap<String, Object>>>() {};
    private final ExternalServiceDefinition externalServiceDefinition;
    private final CommonClient client;
    protected final ElasticSearchClient elasticSearchClient;
    protected final MultivaluedMap<String, Object> defaultHeaders = new MultivaluedHashMap<>();
    protected final MultivaluedMap<String, Object> defaultQueryParams = new MultivaluedHashMap<>();
    private ExternalApi<Object, List<LinkedHashMap<String, Object>>> externalApi;


    public ExternalClient(ExternalServiceDefinition externalServiceDefinition,
                          CommonClient client,
                          ElasticSearchClient elasticSearchClient) {
        this.externalServiceDefinition = externalServiceDefinition;
        this.client = client;
        this.elasticSearchClient = elasticSearchClient;
        setDefaultMultivaluedMaps();
        externalApi = buildRequestApi();
    }

    /**
     * Get INTTRA Schedules (port-pairs) from the external API defined in ExternalServiceDefinition
     * - Create a list of requests, one request for each carrier, origin port and destination port
     * - Maps input query parameters to api specific request parameters
     * - If response is not null, maps api response to INTTRA Schedules
     * - If response is null, calls ElasticSearch APi for results
     * @param inputQueryParams Resolved user requested search parameters, submitted to OS Search API
     * @return List of INTTRA Schedules (port-pairs)
     */
    @Override
    public List<Schedule> getSchedules(Map<String, Object> inputQueryParams) {
        List<Map<String, Object>> requests = buildRequests(inputQueryParams);
        return processRequests(requests);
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
        Map<String, CarrierData> requestedScacs = (Map<String, CarrierData>)inputQueryParams.get(ENRICH_API_CARRIER_MAP);
        Set<String> originPorts = (Set<String>)inputQueryParams.get(ENRICH_ORIGIN_LOC_SET);
        Set<String> destPorts = (Set<String>)inputQueryParams.get(ENRICH_DESTINATION_LOC_SET);
        for (String scac : myScacs) {
            if (requestedScacs.containsKey(scac)) {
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
     * Make an External API call to get Carrier Schedules for each request in the requests list
     * If call fails, default to Elastic Search
     * @param requests List of requests based on user input from OS Search API
     * @return List of INTTRA schedules, either provided by carrier or by ES (on failure)
     */
    private List<Schedule> processRequests(List<Map<String, Object>> requests) {
        List<Schedule> schedules = new ArrayList<>();
        for (Map<String, Object> request : requests) {
            List<LinkedHashMap<String, Object>> carrierResponse = getCarrierResponse(request);
            if (carrierResponse != null) {
                schedules.addAll(mapCarrierResponseToSchedules(carrierResponse));
            } else {
                schedules.addAll(elasticSearchClient.getSchedules(request));
            }
        }
        return schedules;
    }

    @Override
    public List<LinkedHashMap<String, Object>> getCarrierResponse(Map<String, Object> requestQueryParams) {
        MultivaluedMap<String, Object> requestedQueryParams = mapInputQueryParamsToCarrierRequestQueryParams(requestQueryParams);
        MultivaluedMap<String, Object> mergedQueryParams = combineCarrierAndRequestedParams(requestedQueryParams);
        try {
            return externalApi.apply(
                    externalServiceDefinition.getUri(),
                    mergedQueryParams,
                    null,
                    externalServiceDefinition.getRetry(),
                    defaultHeaders,
                    LIST_OF_MAP_TYPE);
        } catch (Exception e) {
            log.error("Call to {} failed with input {}",externalServiceDefinition.getUri(), mergedQueryParams, e);
        }
        return null;
    }

    private MultivaluedMap<String, Object> combineCarrierAndRequestedParams(MultivaluedMap<String, Object> requestedQueryParams) {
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

    private ExternalApi<Object, List<LinkedHashMap<String, Object>>>  buildRequestApi() {
        if (HttpMethod.GET.equalsIgnoreCase(externalServiceDefinition.getMethod())) {
            return (url, params, payload, retries, headers, response) ->
                    client.get(url, params, retries, headers, response);
        }
        return (url, params, payload, retries, headers, response) ->
                client.post(url, payload, retries, headers, response);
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

    /**
     * Map query parameters received by INTTRA's OS API into
     * Carrier specific request query parameters
     * @param inputQueryParam - Request parameters received by INTTRA's OS API
     * @return Request parameters to be sent to Carrier API
     */
    protected abstract MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam);

    /**
     * Maps carrier API response to Schedule object
     * @param carrierResponse List of port-pair responses for a request
     * @return List of Schedule objects to be returned to user
     */
    protected abstract List<Schedule> mapCarrierResponseToSchedules(List<LinkedHashMap<String, Object>> carrierResponse);

}
