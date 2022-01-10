package com.inttra.mercury.txtracking.service;

import io.searchbox.core.SearchResult;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class GetEventDetailsResolver {
    public SearchSourceBuilder buildESRequestToGetEventDetails(String id) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        MatchQueryBuilder queryType = QueryBuilders.matchQuery("eventId" + EventStoreConstants.KEYWORD, id);
        queryBuilder = queryBuilder.must(queryType);
        searchSourceBuilder.query(queryBuilder);
        return searchSourceBuilder;
    }

    public Map buildResponse(SearchResult result) {
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        if (hits.size() > 0)
            return hits.get(0).source;
        else
            return Collections.emptyMap();
    }
}