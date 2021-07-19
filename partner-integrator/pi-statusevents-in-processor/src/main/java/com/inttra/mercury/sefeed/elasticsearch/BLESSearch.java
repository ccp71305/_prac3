package com.inttra.mercury.sefeed.elasticsearch;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.common.support.Json;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.io.RuntimeIOException;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
public class BLESSearch {
    private final JestClient jestClient;
    private static final int RETRY_LIMIT = 3;

    @Inject
    public BLESSearch(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    public List<String> getBLCompanies(String carrierId, String carrierBookingNumber, String blReferenceNumber) {
        if (carrierId == null || (carrierBookingNumber == null && blReferenceNumber == null)) {
            return Collections.emptyList();
        }
        QueryBuilder carrierIdMatchQueryBuilder = QueryBuilders.matchQuery(ElasticsearchSupport.CARRIER_ID, carrierId);
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery()
                .must(carrierIdMatchQueryBuilder);
        if (carrierBookingNumber != null) {
            QueryBuilder carrierBookingNumbersMatchQueryBuilder = QueryBuilders.matchQuery(ElasticsearchSupport.CARRIER_BOOKING_NUMBERS, carrierBookingNumber);
            queryBuilder.must(carrierBookingNumbersMatchQueryBuilder);
        } else {
            QueryBuilder blReferenceNumbersMatchQueryBuilder = QueryBuilders.matchQuery(ElasticsearchSupport.BL_REFERENCE_NUMBERS, blReferenceNumber);
            queryBuilder.must(blReferenceNumbersMatchQueryBuilder);
        }

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(queryBuilder);
        SearchResult result = invoke(searchSourceBuilder);

        Map<String, Object> results = Json.fromJsonArrayString(result.getJsonString(), new TypeReference<>() {
        });
        Map<String, Object> hitResults = (Map<String, Object>) results.getOrDefault("hits", Collections.emptyMap());
        List<Map<String, Object>> hits = (List<Map<String, Object>>) hitResults.getOrDefault("hits", Collections.emptyList());

        if (hits != null && hits.size() > 0) {
            Map<String, Object> source = (Map<String, Object>) hits.get(0).get("_source");
            return (List<String>) source.get(ElasticsearchSupport.COMPANIES_WITH_ACCESS);
        }
        return Collections.emptyList();
    }

    private SearchResult invoke(SearchSourceBuilder searchSourceBuilder) {
        for (int i = 0; i < RETRY_LIMIT; i++) {
            try {
                return jestClient.execute(new Search.Builder(searchSourceBuilder.toString())
                        .addIndex(ElasticsearchSupport.INDEX_NAME)
                        .addType(ElasticsearchSupport.TYPE_NAME)
                        .build());
            } catch (IOException e) {
                log.error("Error while calling BL ES", e);
            }
        }
        throw new RuntimeIOException("Error while calling BL ES after retries!");
    }
}