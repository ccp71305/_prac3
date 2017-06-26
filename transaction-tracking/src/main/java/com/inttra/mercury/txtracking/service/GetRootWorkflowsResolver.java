package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetRootWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetRootWorkflowsResult;
import com.inttra.mercury.txtracking.model.RootWorkflowSummary;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.TermsAggregation;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.max.MaxAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GetRootWorkflowsResolver {

    public SearchSourceBuilder buildESRequestToGetRootWorkflowList(GetRootWorkflowsRequest request) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(0);
        BoolQueryBuilder queryBuilder = QueryBuilders
                .boolQuery();

        if (request.getInboundFilename() != null) {
            MatchQueryBuilder queryPickupFileName = QueryBuilders
                    .matchQuery(EventStoreConstants.META_DATA_PICKUP_FILENAME,
                            request.getInboundFilename());
            queryBuilder = queryBuilder.must(queryPickupFileName);
        }

        if (request.getEdiId() != null) {
            MatchQueryBuilder queryEdiId = QueryBuilders
                    .matchQuery(EventStoreConstants.META_DATA_EDIID,
                            request.getEdiId());
            queryBuilder = queryBuilder.must(queryEdiId);
        }

        if (request.getInterchangeControlNumber() != null) {
            MatchQueryBuilder queryInterchangeControlReferenceNumber = QueryBuilders
                    .matchQuery(EventStoreConstants.META_DATA_INTERCHANGECONTRLNUMBER,
                            request.getInterchangeControlNumber());
            queryBuilder = queryBuilder.must(queryInterchangeControlReferenceNumber);
        }

        if (request.getContext() != null) {
            MatchQueryBuilder queryContextCode = QueryBuilders
                    .matchQuery(EventStoreConstants.META_DATA_CONTEXT_CODE,
                            request.getContext());
            queryBuilder = queryBuilder.must(queryContextCode);
        }

        if (request.getFormat() != null) {
            MatchQueryBuilder queryMessageType = QueryBuilders
                    .matchQuery(EventStoreConstants.META_DATA_MESSAGE_TYPE,
                            request.getFormat());
            queryBuilder = queryBuilder.must(queryMessageType);
        }

        if (request.getIntegrationProfileId() != null) {
            MatchQueryBuilder queryIP = QueryBuilders
                    .matchQuery(EventStoreConstants.META_INTEGRATION_PROFILE_ID,
                            request.getIntegrationProfileId());
            queryBuilder = queryBuilder.must(queryIP);
        }

        if (request.getFromDateTime() != null && request.getToDateTime() != null) {
            RangeQueryBuilder queryDateRange = QueryBuilders
                    .rangeQuery(EventStoreConstants.TIMESTAMP)
                    .gte(request.getFromDateTime())
                    .lte(request.getToDateTime());
            queryBuilder = queryBuilder.must(queryDateRange);
        } else if (request.getFromDateTime() != null) {
            RangeQueryBuilder queryDateRange = QueryBuilders
                    .rangeQuery(EventStoreConstants.TIMESTAMP)
                    .gte(request.getFromDateTime());
            queryBuilder = queryBuilder.must(queryDateRange);
        } else if (request.getToDateTime() != null) {
            RangeQueryBuilder queryDateRange = QueryBuilders
                    .rangeQuery(EventStoreConstants.TIMESTAMP)
                    .lte(request.getToDateTime());
            queryBuilder = queryBuilder.must(queryDateRange);
        }
        searchSourceBuilder.query(queryBuilder);
        MaxAggregationBuilder maxTimestampAggr = AggregationBuilders
                .max("max_timestamp")
                .field("timestamp");

        TermsAggregationBuilder agg = AggregationBuilders
                .terms(EventStoreConstants.AGGREGATION_TERMS)
                .field(EventStoreConstants.ROOT_WORKFLOW_ID).size(100)
                .order(Terms.Order.aggregation("max_timestamp", false))
                .subAggregation(maxTimestampAggr);

        searchSourceBuilder.aggregation(agg);
        return searchSourceBuilder;
    }

    public SearchSourceBuilder buildESRequestToGetIntegrationProfileId(String integrationProfileName) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(1);
        BoolQueryBuilder queryBuilder = QueryBuilders
                .boolQuery();
        MatchQueryBuilder queryIPName = QueryBuilders
                .matchQuery("integrationProfile.name",
                        integrationProfileName);
        queryBuilder = queryBuilder.must(queryIPName);
        searchSourceBuilder.query(queryBuilder);
        return searchSourceBuilder;
    }

    public SearchSourceBuilder buildESRequestToGetRootWorkflowTimeStamp(List<String> rootWorkflowIds) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{EventStoreConstants.ROOT_WORKFLOW_ID,
                        EventStoreConstants.START_TIMESTAMP},
                new String[]{});
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        String[] rIds = rootWorkflowIds.toArray(new String[rootWorkflowIds.size()]);
        boolQuery.filter(QueryBuilders.termsQuery(EventStoreConstants.WORKFLOW_ID, rIds));
        boolQuery.must(QueryBuilders.matchQuery(EventStoreConstants.TYPE,
                EventStoreConstants.START_WORKFLOW_TYPE_VAL));
        searchSourceBuilder.query(boolQuery);
        searchSourceBuilder.sort(EventStoreConstants.START_TIMESTAMP, SortOrder.DESC);
        return searchSourceBuilder;
    }

    public SearchSourceBuilder buildESRequestToGetIntegrationProfileName(List<String> rootWorkflowIds) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{EventStoreConstants.ROOT_WORKFLOW_ID,
                        EventStoreConstants.META_DATA_INTEGRATION_PROFILE_NAME},
                new String[]{});
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        String[] rIds = rootWorkflowIds.toArray(new String[rootWorkflowIds.size()]);
        boolQuery.filter(QueryBuilders.termsQuery(EventStoreConstants.ROOT_WORKFLOW_ID, rIds));
        searchSourceBuilder.query(boolQuery);
        return searchSourceBuilder;
    }

    public List<String> buildRootWorkflowIdList(SearchResult result) {

        if (result.getAggregations().
                getTermsAggregation(EventStoreConstants.AGGREGATION_TERMS) != null) {
            List<TermsAggregation.Entry> list = result.getAggregations().
                    getTermsAggregation(EventStoreConstants.AGGREGATION_TERMS).getBuckets();
            return list.stream().map(TermsAggregation.Entry::getKey).collect(Collectors.toList());

        } else {
            return Collections.emptyList();
        }
    }

    public GetRootWorkflowsResult buildGetRootWorkflowsResultWithTimestamp(SearchResult result) {
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        List<RootWorkflowSummary> list = hits.stream().map(x -> new RootWorkflowSummary(
                (String) x.source.get(EventStoreConstants.ROOT_WORKFLOW_ID),
                null,
                (String) x.source.get(EventStoreConstants.START_TIMESTAMP)))
                .collect(Collectors.toList());
        return new GetRootWorkflowsResult(list);
    }

    public GetRootWorkflowsResult buildGetRootWorkflowsResultWithIntegrationProfileName(SearchResult result) {
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        List<RootWorkflowSummary> list = hits.stream().map(x -> new RootWorkflowSummary(
                (String) x.source.get(EventStoreConstants.ROOT_WORKFLOW_ID),
                (String) ((Map) x.source.get("integrationProfile")).get("name"),
                null))
                .collect(Collectors.toList());
        return new GetRootWorkflowsResult(list);
    }

    public int getIntegrationProfileId(SearchResult result) {
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        SearchResult.Hit<Map, Void> hit = hits.get(0);
        Map map = (Map) hit.source.get("integrationProfile");
        return ((Double) map.get("integrationProfileId")).intValue();
    }

}
