package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.WorkflowSummary;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GetWorkflowsResolver {

    public SearchSourceBuilder buildESRequestToGetWorkflowList(GetWorkflowsRequest request) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        String type = "inboundSplit";
        searchSourceBuilder.size(0);
        BoolQueryBuilder queryBuilder = QueryBuilders
                .boolQuery();
        int searchParameterCount = 0;
        if (request.getFormat() != null) {
            queryBuilder = searchAttrBuilder(queryBuilder, "format", request.getFormat(), type);
            searchParameterCount++;
        }
        if (request.getContext() != null) {
            queryBuilder = searchAttrBuilder(queryBuilder, "context", request.getContext(), type);
            searchParameterCount++;
        }
        if (request.getCarrierScac() != null) {
            queryBuilder = searchAttrBuilder(queryBuilder, "carrierScac", request.getCarrierScac(),
                    type);
            searchParameterCount++;
        }
        if (request.getBookingNumber() != null) {
            queryBuilder = searchAttrBuilder(queryBuilder, "bookingNumber", request.getBookingNumber(),
                    type);
            searchParameterCount++;
        }
        if (request.getBlNumber() != null) {
            queryBuilder = searchAttrBuilder(queryBuilder, "blNumber", request.getBlNumber(),
                    type);
            searchParameterCount++;
        }
        if (request.getStatus() != null) {
            queryBuilder = searchAttrBuilder(queryBuilder, "status", request.getStatus(),
                    type);
            searchParameterCount++;
        }
        queryBuilder = dateQueryBuilder(request, queryBuilder, type);
        if (request.getFromDateTime() != null || request.getToDateTime() != null) {
            searchParameterCount++;
        }
        searchSourceBuilder.query(queryBuilder);
        MaxAggregationBuilder maxTimestampAggr = AggregationBuilders
                .max("max_timestamp")
                .field("timestamp");
        TermsAggregationBuilder agg = AggregationBuilders
                .terms(EventStoreConstants.AGGREGATION_TERMS)
                .field(EventStoreConstants.WORKFLOW_ID).size(10)
                .minDocCount(searchParameterCount)
                .order(Terms.Order.aggregation("max_timestamp", false))
                .subAggregation(maxTimestampAggr);
        searchSourceBuilder.aggregation(agg);
        return searchSourceBuilder;
    }

    private BoolQueryBuilder dateQueryBuilder(GetWorkflowsRequest request, BoolQueryBuilder queryBuilder,
                                              String type) {
        RangeQueryBuilder queryDateRange = null;
        if (request.getFromDateTime() != null && request.getToDateTime() != null) {
            queryDateRange = QueryBuilders
                    .rangeQuery("value")
                    .gte(request.getFromDateTime())
                    .lte(request.getToDateTime());
        } else if (request.getFromDateTime() != null) {
            queryDateRange = QueryBuilders
                    .rangeQuery("value")
                    .gte(request.getFromDateTime());
        } else if (request.getToDateTime() != null) {
            queryDateRange = QueryBuilders
                    .rangeQuery("value")
                    .lte(request.getToDateTime());
        }
        if (queryDateRange != null) {
            MatchQueryBuilder queryDateKey = QueryBuilders
                    .matchQuery("name", "timestamp");
            MatchQueryBuilder queryType = QueryBuilders
                    .matchQuery("type", type);
            queryBuilder = queryBuilder.should(QueryBuilders.boolQuery()
                    .must(queryType)
                    .must(queryDateRange)
                    .must(queryDateKey));
        }
        return queryBuilder;
    }

    public SearchSourceBuilder buildESRequestToGetRootWorkflows(List<String> workflowIds) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{EventStoreConstants.ROOT_WORKFLOW_ID,
                        EventStoreConstants.START_TIMESTAMP,
                        EventStoreConstants.WORKFLOW_ID},
                new String[]{});
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        String[] rIds = workflowIds.toArray(new String[workflowIds.size()]);
        boolQuery.filter(QueryBuilders.termsQuery(EventStoreConstants.WORKFLOW_ID, rIds));
        boolQuery.must(QueryBuilders.matchQuery(EventStoreConstants.TYPE,
                EventStoreConstants.START_WORKFLOW_TYPE_VAL));
        searchSourceBuilder.query(boolQuery);
        searchSourceBuilder.sort(EventStoreConstants.START_TIMESTAMP, SortOrder.DESC);
        return searchSourceBuilder;
    }

    public List<String> buildWorkflowIdList(SearchResult result) {
        if (result.getAggregations().
                getTermsAggregation(EventStoreConstants.AGGREGATION_TERMS) != null) {
            List<TermsAggregation.Entry> list = result.getAggregations().
                    getTermsAggregation(EventStoreConstants.AGGREGATION_TERMS).getBuckets();
            return list.stream().map(TermsAggregation.Entry::getKey).collect(Collectors.toList());
        } else {
            return null;
        }
    }

    public GetWorkflowsResult buildGetWorkflowsResultWithRoot(SearchResult result) {
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        List<WorkflowSummary> lst = new ArrayList<>();
        for (SearchResult.Hit<Map, Void> hit : hits) {
            WorkflowSummary workflowSummary = new WorkflowSummary();
            workflowSummary.setRootWorkflowId((String) hit.source.get(EventStoreConstants.ROOT_WORKFLOW_ID));
            workflowSummary.setStartTimestamp((String) hit.source.get(EventStoreConstants.START_TIMESTAMP));
            workflowSummary.setWorkflowId((String) hit.source.get(EventStoreConstants.WORKFLOW_ID));
            lst.add(workflowSummary);
        }
        return new GetWorkflowsResult(lst);
    }

    private BoolQueryBuilder searchAttrBuilder(BoolQueryBuilder queryBuilder, String searchKey, String searchValue,
                                               String type) {
        MatchQueryBuilder queryPickupFileNameKey = QueryBuilders
                .matchQuery("name", searchKey);
        MatchQueryBuilder queryPickupFileNameValue = QueryBuilders
                .matchQuery("value", searchValue);
        MatchQueryBuilder queryType = QueryBuilders
                .matchQuery("type", type);
        return queryBuilder.should(
                QueryBuilders.boolQuery()
                        .must(queryPickupFileNameKey)
                        .must(queryPickupFileNameValue)
                        .must(queryType));
    }
}
