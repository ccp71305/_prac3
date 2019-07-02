package com.inttra.mercury.oceanschedules.client.external.elasticsearch;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClientInterface;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * TODO: Complete implementation
 * Search Elasticsearch for Ocean Schedules, based on fixed query
 * Query is fairly static. Elements which can change are
 *  - Carriers
 *  - Date Type
 *  - Date range
 *  - Location codes
 */
@Slf4j
public class ElasticSearchClient implements ExternalClientInterface<SearchResult> {
    private static final String ES_API_KEY = "es_api";
    private final static String ES_INDEX = "oceanschedules-data";
    private final JestClient jestClient;
    private final ExternalServiceDefinition externalServiceDefinition;
    private OceanSchedulesConfig config;

    @Inject
    public ElasticSearchClient(@Named(ES_API_KEY) ExternalServiceDefinition externalServiceDefinition,
                               JestClient jestClient,
                               OceanSchedulesConfig config) {
        this.externalServiceDefinition = externalServiceDefinition;
        this.jestClient = jestClient;
        this.config = config;
    }

    @Override
    public List<Schedule> getSchedules(Map<String, Object> inputQueryParams) {
        SearchResult response = getCarrierResponse(inputQueryParams);
        if (response != null) {
            return mapCarrierResponseToSchedules(response);
        }
        return Collections.emptyList();
    }

    @Override
    public ExternalServiceDefinition getExternalServiceDefinition() {
        return externalServiceDefinition;
    }

    @Override
    public SearchResult getCarrierResponse(Map<String, Object> inputQueryParams) {
        QueryBuilder qb = QueryBuilders.boolQuery();

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(qb);
        searchSourceBuilder.from(0);
        searchSourceBuilder.size(500);

        Search search = new Search.Builder(searchSourceBuilder.toString())
                // multiple index or types can be added.
                .addIndex(config.getElasticSearchConfig().getOceanschedulesIndex())
                .build();
        try {
            return jestClient.execute(search);
        } catch (IOException e) {
            log.error("Exception executing ES search {}", searchSourceBuilder.toString(), e);
        }
        return null;
    }

    private List<Schedule> mapCarrierResponseToSchedules(SearchResult response) {
        return new ArrayList<>();
    }

}
