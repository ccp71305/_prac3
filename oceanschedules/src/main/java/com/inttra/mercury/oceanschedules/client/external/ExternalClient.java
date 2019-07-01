package com.inttra.mercury.oceanschedules.client.external;

import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchQueryBuilder;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Map;

/**
 * Provides access to external API
 * Assumed to be carrier integration, to get Ocean Schedules
 */
@Slf4j
public abstract class ExternalClient {
    private static final GenericType<List<Map<String, String>>> LIST_OF_MAP_TYPE = new GenericType<List<Map<String, String>>>() {};
    private final ExternalServiceDefinition externalServiceDefinition;
    private final CommonClient client;
    private final ElasticSearchQueryBuilder elasticSearchQueryBuilder;
    private ExternalApi<Object, List<Map<String, String>>> externalApi;

    public ExternalClient(ExternalServiceDefinition externalServiceDefinition,
                          CommonClient client,
                          ElasticSearchQueryBuilder elasticSearchQueryBuilder) {
        this.externalServiceDefinition = externalServiceDefinition;
        this.client = client;
        this.elasticSearchQueryBuilder = elasticSearchQueryBuilder;
        setMultivaluedMaps();
        externalApi = buildRequestApi();
    }

    public List<Schedule> getSchedules(Map<String, Object> inputQueryParams) {
        List<Schedule> response = getCarrierResponse(inputQueryParams);
        if (response == null) {
            response = elasticSearchQueryBuilder.getSchedules(inputQueryParams);
        }
        return response;
    }

    private List<Schedule> getCarrierResponse(Map<String, Object> inputQueryParams) {
        MultivaluedMap<String, String> requestedQueryParams = mapInputQueryParamsToCarrierRequestQueryParams(inputQueryParams);
        MultivaluedMap<String, String> queryParams = combineCarrierAndRequestedParams(requestedQueryParams);
        try {
            List<Map<String, String>> carrierResponse = externalApi.apply(
                    externalServiceDefinition.getUri(),
                    queryParams,
                    null,
                    externalServiceDefinition.getRetry(),
                    externalServiceDefinition.getDefaultHeaders(),
                    LIST_OF_MAP_TYPE);
            return mapCarrierResponseToSchedules(carrierResponse);
        } catch (Exception e) {
            log.debug("Call to Carrier API failed or error with mapping response to Schedules", e);
            return null;
        }
    }

    private MultivaluedMap<String, String> combineCarrierAndRequestedParams(MultivaluedMap<String, String> requestedQueryParams) {
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        mergeMultivaluedMap(externalServiceDefinition.getDefaultQueryParams(), queryParams);
        mergeMultivaluedMap(requestedQueryParams, queryParams);
        return queryParams;
    }

    private void mergeMultivaluedMap(MultivaluedMap<String, String> source, MultivaluedMap<String, String> destination) {
        if (source != null && destination != null) {
            for (Map.Entry<String, List<String>> entry : source.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && entry.getValue().size() > 0) {
                    destination.addAll(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    private ExternalApi<Object, List<Map<String, String>>>  buildRequestApi() {
        if (HttpMethod.GET.equalsIgnoreCase(externalServiceDefinition.getMethod())) {
            return (url, params, payload, retries, headers, response) ->
                    client.get(url, params, retries, headers, response);
        }
        return (url, params, payload, retries, headers, response) ->
                client.post(url, payload, retries, headers, response);
    }

    private void setMultivaluedMaps() {
        setDefaultQueryParams();
        setDefaultHeaders();
    }

    private void setDefaultQueryParams() {
        externalServiceDefinition.setDefaultQueryParams(copyToMultivaluedMap(externalServiceDefinition.getQueryParams()));
    }

    private void setDefaultHeaders() {
        externalServiceDefinition.setDefaultHeaders(copyToMultivaluedMap(externalServiceDefinition.getHeaders()));
    }

    private <T, U> MultivaluedMap<String, U> copyToMultivaluedMap(Map<String, T> source) {
        MultivaluedMap<String, U> destination = new MultivaluedHashMap<>();
        if (source != null) {
            for (Map.Entry<String, T> entry : source.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null) {
                    destination.add(entry.getKey(), (U)entry.getValue());
                }
            }
        }
        return destination;
    }

    /**
     * Map query parameters received by INTTRA's OS API into
     * Carrier specific request query parameters
     * @param inputQueryParam - Request parameters received by INTTRA's OS API
     * @return Request parameters to be sent to Carrier API
     */
    protected abstract MultivaluedMap<String, String> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam);

    /**
     * Maps carrier API response to Schedule object
     * @param carrierResponse List of port-pair responses for a request
     * @return List of Schedule objects to be returned to user
     */
    protected abstract List<Schedule> mapCarrierResponseToSchedules(List<Map<String, String>> carrierResponse);

}
