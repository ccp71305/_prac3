package com.inttra.mercury.booking.elasticsearch;

import com.google.inject.Inject;
import com.inttra.mercury.booking.resources.BookingSummaryResponse;
import com.inttra.mercury.model.Bucket;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.Aggregation;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Slf4j
public class BookingElasticSearchService {
    private JestClient client;

    @Inject
    public BookingElasticSearchService(JestClient client) {
        this.client = client;
    }

    public BookingSummaryResponse getBookingSummary(Integer companyId, LocalDateTime fromDateTime) {
        SearchSourceBuilder searchSourceBuilder = buildElasticSearchRequest(companyId, fromDateTime);
        SearchResult result = invoke(searchSourceBuilder, ElasticsearchSupport.INDEX_NAME);
        MetricAggregation aggregations = result.getAggregations();
        String[] aggregationNames = {ElasticsearchSupport.AGGREGATION_NAME};
        List<TermsAggregation> termsAggregations = Arrays.stream(aggregationNames)
                .map(aggregations::getTermsAggregation)
                .collect(toList());

        Map<String, List<Bucket>> bookingAggregation = termsAggregations.stream().filter(Objects :: nonNull).
                collect(Collectors.toMap(Aggregation::getName, e -> e.getBuckets().stream().filter(Objects :: nonNull)
                .map(bucket -> new Bucket(bucket.getKey(), bucket.getCount())).collect(toList())));

        Map<String, Long> bookingSummaryMap = bookingAggregation.get(ElasticsearchSupport.AGGREGATION_NAME).stream().
                collect(Collectors.toMap(Bucket :: getKey, Bucket ::getCount));

        BookingSummaryResponse response = new BookingSummaryResponse(
                bookingSummaryMap.get("Cancelled"),
                bookingSummaryMap.get("Confirmed"),
                bookingSummaryMap.get("Declined"),
                bookingSummaryMap.get("Pending"),
                bookingSummaryMap.get("Replaced"),
                bookingSummaryMap.get("Requested"),
                bookingSummaryMap.get("Amended"));
        return response;
    }

    private SearchSourceBuilder buildElasticSearchRequest(Integer companyId, LocalDateTime fromDateTime) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(ElasticsearchSupport.MAX_RESULT_SET_SIZE);
        BoolQueryBuilder queryBuilder =  QueryBuilders.boolQuery();
        queryBuilder.must(QueryBuilders.matchQuery(ElasticsearchSupport.REQUESTOR_FIELD, companyId));

        RangeQueryBuilder rangeQueryBuilder = QueryBuilders.rangeQuery(ElasticsearchSupport.LAST_MODIFIED_DATE_FIELD);
        String formattedDate = fromDateTime.format(DateTimeFormatter.ofPattern(ElasticsearchSupport.DATE_FORMAT));
        rangeQueryBuilder.gt(fromDateTime);
        TermsAggregationBuilder aggrigationBuilder = AggregationBuilders.terms(ElasticsearchSupport.AGGREGATION_NAME).field(ElasticsearchSupport.STATE_FIELD);
        searchSourceBuilder.query(queryBuilder);
        searchSourceBuilder.aggregation(aggrigationBuilder);
        return searchSourceBuilder;
    }

    private static MatchQueryBuilder addToQuery(MatchQueryBuilder queryBuilder, String fieldName, String value) {
        MatchQueryBuilder qBuilder = queryBuilder;
        if (value != null) {
            qBuilder = QueryBuilders
                    .matchQuery(fieldName, value);
        }
        return qBuilder;
    }

    private SearchResult invoke(SearchSourceBuilder searchSourceBuilder, String index) {
        Search search = new Search.Builder(searchSourceBuilder.toString())
                .addIndex(index)
                .build();
        try {
            return client.execute(search);
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }
}
