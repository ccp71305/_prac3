package com.inttra.mercury.booking.elasticsearch;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.resources.BookingSummaryResponse;
import com.inttra.mercury.model.Bucket;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.*;
import io.searchbox.core.search.aggregation.Aggregation;
import io.searchbox.core.search.aggregation.TermsAggregation;
import jdk.nashorn.internal.objects.NativeArray;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.*;
import org.elasticsearch.search.aggregations.AggregationBuilder;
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
        SearchResult result = invoke(searchSourceBuilder, ElasticsearchSupport.INDEX_NAME, ElasticsearchSupport.TYPE_NAME);
        MetricAggregation aggregations = result.getAggregations();
        String[] aggregationNames = {"summary"};
        List<TermsAggregation> termsAggregations = Arrays.stream(aggregationNames)
                .map(aggregations::getTermsAggregation)
                .collect(toList());
        Map<String, List<Bucket>> bookingAggregation = termsAggregations.stream().collect
                (Collectors.toMap(Aggregation::getName, e -> e.getBuckets().stream()
        .map(bucket -> new Bucket(bucket.getKey(), bucket.getCount())).collect(toList())));
        /*
        Here I need some help where the request generated I hit it through postman
        but same request through the app is not giving the result
         */

        long amendedStatusCount=0;
        long cancelledStatusCount=0;
        long confirmedStatusCount=0;
        long declinedStatusCount=0;
        long pendingStatusCount=0;
        long replacedStatusCount=0;
        long requestedStatusCount=0;
        return new BookingSummaryResponse(amendedStatusCount,cancelledStatusCount,confirmedStatusCount,declinedStatusCount,
                pendingStatusCount,replacedStatusCount,requestedStatusCount);
    }

    private SearchSourceBuilder buildElasticSearchRequest(Integer companyId, LocalDateTime fromDateTime) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(ElasticsearchSupport.MAX_RESULT_SET_SIZE);
        BoolQueryBuilder queryBuilder =  QueryBuilders.boolQuery();
        queryBuilder.must(QueryBuilders.matchQuery(ElasticsearchSupport.REQUESTOR_FIELD, companyId));
        RangeQueryBuilder rangeQueryBuilder = QueryBuilders.rangeQuery(ElasticsearchSupport.LAST_MODIFIED_DATE_FIELD);
        String formattedDate = fromDateTime.format(DateTimeFormatter.ofPattern(ElasticsearchSupport.DATE_FORMAT));
        rangeQueryBuilder.gt(fromDateTime);
        TermsAggregationBuilder aggrigationBuilder = AggregationBuilders.terms("summary").field(ElasticsearchSupport.STATE_FIELD);
        queryBuilder.must(rangeQueryBuilder);
        searchSourceBuilder.query(queryBuilder);
        searchSourceBuilder.aggregation(aggrigationBuilder);
        return searchSourceBuilder;
    }

    private static MatchQueryBuilder addToQuery(MatchQueryBuilder queryBuilder, String fieldName, String value) {
        MatchQueryBuilder qBuilder = queryBuilder;
        if (value != null) {
            qBuilder = QueryBuilders
                    .matchQuery(fieldName, value);

            //qBuilder = QueryBuilders.matchQuery(fieldName, value);
//            qBuilder = queryBuilder.queryName(queryPickupFileName);
  //          qBuilder = queryBuilder.must(queryPickupFileName);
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
