package com.inttra.mercury.oceanschedules.client.external.hamburgsud;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.hamburgsud.model.HsSchedule;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Manages submitting requests to HS Schedule API and converting responses to INTTRA Schedules
 */
@Singleton
@Slf4j
public class HamburgSudClient extends ExternalClient<Object, List<HsSchedule>> {
    private static final String HS_API_KEY = "cma";
    private static final GenericType<List<HsSchedule>> responseType = new GenericType<List<HsSchedule>>(){};

    @Inject
    public HamburgSudClient(@Named(HS_API_KEY) ExternalServiceDefinition externalServiceDefinition,
                     CommonClient client,
                     ElasticSearchClient elasticSearchClient) {
        super(externalServiceDefinition, client, elasticSearchClient);
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        return new MultivaluedHashMap<>();
    }

    @Override
    protected GenericType<List<HsSchedule>> getResponseType() {
        return responseType;
    }

    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(List<HsSchedule> carrierResponse) {
        return Collections.emptyList();
    }

}
