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
        updateRequestMaps();
        externalApi = buildRequestApi();
    }

    public List<Schedule> gerSchedules(Map<String, Object> inputQueryParams) {
        List<Schedule> response = getCarrierResponse(inputQueryParams);
        if (response == null) {
            response = elasticSearchQueryBuilder.gerSchedules(inputQueryParams);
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
                    externalServiceDefinition.getRequestHeaders(),
                    LIST_OF_MAP_TYPE);
            return mapCarrierResponseToSchedules(carrierResponse);
        } catch (Exception e) {
            return null;
        }
    }

    private MultivaluedMap<String, String> combineCarrierAndRequestedParams(MultivaluedMap<String, String> requestedQueryParams) {
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        mergeMultivaluedMap(externalServiceDefinition.getRequestQueryParams(), queryParams);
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

    private void updateRequestMaps() {
        setRequestQueryParams();
        setRequestedHeaders();
    }

    private void setRequestQueryParams() {
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        for (Map.Entry<String, String> entry : externalServiceDefinition.getQueryParams().entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null && !entry.getValue().isEmpty()) {
                queryParams.add(entry.getKey(), entry.getValue());
            }
        }
        externalServiceDefinition.setRequestQueryParams(queryParams);
    }

    private void setRequestedHeaders() {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        for (Map.Entry<String, String> entry : externalServiceDefinition.getHeaders().entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null && !entry.getValue().isEmpty()) {
                headers.add(entry.getKey(), entry.getValue());
            }
        }
        externalServiceDefinition.setRequestHeaders(headers);
    }

    protected abstract MultivaluedMap<String, String> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam);
    protected abstract List<Schedule> mapCarrierResponseToSchedules(List<Map<String, String>> carrierResponse);

}
