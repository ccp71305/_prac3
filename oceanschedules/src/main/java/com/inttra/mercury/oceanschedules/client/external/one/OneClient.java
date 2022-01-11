package com.inttra.mercury.oceanschedules.client.external.one;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.one.auth.OneAuthClient;
import com.inttra.mercury.oceanschedules.client.external.one.auth.model.OneToken;
import com.inttra.mercury.oceanschedules.client.external.one.model.VslSkd;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DIRECT_ONLY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ONE_DEF_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE_TYPE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.WEEKS_OUT;

@Singleton
@Slf4j
public class OneClient extends ExternalClient<VslSkd> {
    private static final GenericType<VslSkd> responseType = new GenericType<>(){};

    public static final String ONE_ORIGIN_PORT = "originPort";
    public static final String ONE_DESTINATION_PORT = "destinationPort";
    public static final String ONE_SEARCH_BY_DEPARTURE_DATE = "BY_DEPARTURE_DATE";
    public static final String ONE_SEARCH_BY_ARRIVAL_DATE = "BY_ARRIVAL_DATE";
    private final OneAuthClient oneAuthClient;


    @Inject
    public OneClient(@Named(ONE_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                     Client client,
                     ElasticSearchClient elasticSearchClient,
                     OneAuthClient oneAuthClient) {
        super(externalServiceDefinition, client, elasticSearchClient);
        this.oneAuthClient = oneAuthClient;
    }


    @Override
    protected MultivaluedMap<String, Object> getHeaders() {
        MultivaluedMap<String, Object> headers = super.getHeaders();
        OneToken token = oneAuthClient.getToken();
        headers.add("apikey", token.getClient_id());
        headers.add("Authorization", "Bearer " + token.getAccess_token());
        return headers;
    }


    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> oneRequest = new MultivaluedHashMap<>();
        oneRequest.add(ONE_ORIGIN_PORT, inputQueryParam.get(ORIGIN_PORT));
        oneRequest.add(ONE_DESTINATION_PORT, inputQueryParam.get(DESTINATION_PORT));
        oneRequest.add(SEARCH_DATE, inputQueryParam.get(SEARCH_DATE));
        oneRequest.add(WEEKS_OUT, inputQueryParam.get(WEEKS_OUT));
        oneRequest.add(DIRECT_ONLY, inputQueryParam.get(DIRECT_ONLY));

        if (inputQueryParam.get(SEARCH_DATE_TYPE).equals("ByDepartureDate")) {
            oneRequest.add(SEARCH_DATE_TYPE, ONE_SEARCH_BY_DEPARTURE_DATE);
        } else if (inputQueryParam.get(SEARCH_DATE_TYPE).equals("ByArrivalDate")) {
            oneRequest.add(SEARCH_DATE_TYPE, ONE_SEARCH_BY_ARRIVAL_DATE);
        }
        return oneRequest;
    }


    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(VslSkd carrierResponse) {
        return null;
    }


    @Override
    protected GenericType<VslSkd> getResponseType() {
        return responseType;
    }
}
