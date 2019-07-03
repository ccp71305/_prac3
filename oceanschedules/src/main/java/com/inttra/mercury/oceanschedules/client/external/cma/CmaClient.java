package com.inttra.mercury.oceanschedules.client.external.cma;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * TODO: Complete implementation
 */
@Singleton
@Slf4j
public class CmaClient extends ExternalClient<List<Map<String, Object>>> {
    private static final String CMA_API_KEY = "cma";

    @Inject
    public CmaClient(@Named(CMA_API_KEY) ExternalServiceDefinition externalServiceDefinition,
                     CommonClient client,
                     ElasticSearchClient elasticSearchClient) {
        super(externalServiceDefinition, client, elasticSearchClient);
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        return new MultivaluedHashMap<>();
    }

    @Override
    protected List<Schedule> mapCarrierResponseToSchedules(List<Map<String, Object>> carrierResponse) {
        return new ArrayList<>();
    }

}
