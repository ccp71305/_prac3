package com.inttra.mercury.oceanschedules.client.external.elasticsearch;

import com.google.inject.Inject;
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
public class ElasticSearchQueryBuilder {
    private final static String ES_INDEX = "oceanschedules-data";
    private final JestClient jestClient;

    @Inject
    public ElasticSearchQueryBuilder(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    public List<Schedule> getSchedules(Map<String, Object> inputQueryParams) {
        QueryBuilder qb = QueryBuilders
                .boolQuery();

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(qb);
        searchSourceBuilder.from(0);
        searchSourceBuilder.size(500);

        Search search = new Search.Builder(searchSourceBuilder.toString())
                // multiple index or types can be added.
                .addIndex(ES_INDEX)
                .build();
        try {
            SearchResult result = jestClient.execute(search);
        } catch (IOException e) {
            log.error("Exception executing ES search {}", searchSourceBuilder.toString(), e);
        }

        return new ArrayList<>();
    }

}
