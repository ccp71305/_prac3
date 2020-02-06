package com.inttra.mercury.booking.elasticsearch;

import com.inttra.mercury.booking.model.BookingState;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class BookingElasticSearchService {
    private JestClient client;

    public BookingElasticSearchService(JestClient client) {
        this.client = client;
    }

    public void getSISummary(Integer companyId, LocalDateTime fromDateTime) {

        SearchSourceBuilder searchSourceBuilder = buildElasticSearchRequest(companyId, fromDateTime);
        SearchResult result = invoke(searchSourceBuilder, ElasticsearchSupport.INDEX_NAME, ElasticsearchSupport.TYPE_NAME);
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        long requestCount = hits.stream()
                .filter(si -> SIState.valueOf((String) si.source.get(ElasticsearchSupport.STATE_FIELD)) == BookingState.REQUEST)
                .count();
        long pendingCount = hits.stream()
                .filter(si -> SIState.valueOf((String) si.source.get(ElasticsearchSupport.STATE_FIELD)) == BookingState.PENDING)
                .count();
        long confirmCount = hits.stream()
                .filter(si -> SIState.valueOf((String) si.source.get(ElasticsearchSupport.STATE_FIELD)) == BookingState.CONFIRM)
                .count();
        long amendCount = hits.stream()
                .filter(si -> SIState.valueOf((String) si.source.get(ElasticsearchSupport.STATE_FIELD)) == BookingState.AMEND)
                .count();
        long declineCount = hits.stream()
                .filter(si -> SIState.valueOf((String) si.source.get(ElasticsearchSupport.STATE_FIELD)) == BookingState.DECLINE)
                .count();
        long cancelCount = hits.stream()
                .filter(si -> SIState.valueOf((String) si.source.get(ElasticsearchSupport.STATE_FIELD)) == BookingState.CANCEL)
                .count();
        long replacedCount = hits.stream()
                .filter(si -> SIState.valueOf((String) si.source.get(ElasticsearchSupport.STATE_FIELD)) == BookingState.REPLACE)
                .count();
        List siIds = hits.stream()
                .map(x -> x.source.get(ElasticsearchSupport.SI_FIELD))
                .collect(Collectors.toList());
        return null;
        //return new ElasticSearchResponse(submittedCount, replacedCount, siIds);
    }

    private SearchSourceBuilder buildElasticSearchRequest(Integer companyId, LocalDateTime fromDateTime) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(ElasticsearchSupport.MAX_RESULT_SET_SIZE);
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        searchSourceBuilder.query(queryBuilder);
        queryBuilder = addToQuery(queryBuilder, ElasticsearchSupport.REQUESTOR_FIELD, String.valueOf(companyId));
        String formattedDate = fromDateTime.format(DateTimeFormatter.ofPattern(ElasticsearchSupport.DATE_FORMAT));
        RangeQueryBuilder queryDateRange = QueryBuilders
                .rangeQuery(ElasticsearchSupport.LAST_MODIFIED_DATE_FIELD)
                .gte(formattedDate);
        queryBuilder.must(queryDateRange);
        searchSourceBuilder.query(queryBuilder);
        return searchSourceBuilder;
    }

    private static BoolQueryBuilder addToQuery(BoolQueryBuilder queryBuilder, String fieldName, String value) {
        BoolQueryBuilder qBuilder = queryBuilder;
        if (value != null) {
            MatchQueryBuilder queryPickupFileName = QueryBuilders
                    .matchQuery(fieldName, value);
            qBuilder = queryBuilder.must(queryPickupFileName);
        }
        return qBuilder;
    }

    private SearchResult invoke(SearchSourceBuilder searchSourceBuilder, String index, String type) {
        Search search = new Search.Builder(searchSourceBuilder.toString())
                .addIndex(index)
                .addType(type)
                .build();
        try {
            return client.execute(search);
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }
}
