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
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Search Elasticsearch for Ocean Schedules, based on fixed query
 * Query is fairly static. Elements which can change are
 *  - Carriers
 *  - Date Type
 *  - Date range
 *  - Location codes
 */
@Slf4j
public class ElasticSearchQueryBuilder {
    private final JestClient jestClient;

    @Inject
    public ElasticSearchQueryBuilder(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    public List<Schedule> gerSchedules(Map<String, Object> inputQueryParams) {
        String carrierIds = (String)inputQueryParams.getOrDefault("CARRIER_ID", "7,1,3,316");
        List<String> carrierIdList = Arrays.asList(carrierIds.split(","));
        QueryBuilder carrierQuery = QueryBuilders
                .termsQuery("CARRIER_ID", carrierIdList);

        QueryBuilder rangeQuery = QueryBuilders
                .rangeQuery("LOAD_DEPARTURE_DATE")
                .from("2018-11-01 00:00:00.0")
                .to("2019-01-11 00:00:00.0")
                .format("yyyy-MM-dd HH:mm:ss.S")
                .includeLower(true)
                .includeUpper(false);

        List<String> origins = Arrays.asList("USNYC", "USEWR");
        QueryBuilder originQuery = QueryBuilders
                .termsQuery("LOAD_PORT_UN_CODE", origins);

        List<String> destinations = Arrays.asList("CNSHA", "CNSHG");
        QueryBuilder destinationQuery = QueryBuilders
                .termsQuery("DESTINATION_PORT_UN_CODE", destinations);

        QueryBuilder qb = QueryBuilders
                .boolQuery()
                .must(carrierQuery)
                .filter(rangeQuery)
                .filter(originQuery)
                .filter(destinationQuery);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(qb);
        searchSourceBuilder.from(0);
        searchSourceBuilder.size(500);

        Search search = new Search.Builder(searchSourceBuilder.toString())
                // multiple index or types can be added.
                .addIndex("oceanschedules-data")
                .build();
        try {
            SearchResult result = jestClient.execute(search);
        } catch (IOException e) {
            log.error("Exception executing ES search {}", searchSourceBuilder.toString(), e);
        }

        return new ArrayList<>();
    }

}
