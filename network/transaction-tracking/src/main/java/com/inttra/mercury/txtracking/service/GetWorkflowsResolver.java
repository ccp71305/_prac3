package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.WorkflowSummary;
import io.searchbox.core.SearchResult;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import java.util.List;
import java.util.stream.Collectors;

public class GetWorkflowsResolver {
    public SearchSourceBuilder buildESRequestToGetWorkflowList(GetWorkflowsRequest request) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(10);
        searchSourceBuilder.fetchSource(new String[]{EventStoreConstants.ROOT_WORKFLOW_ID,
                        EventStoreConstants.PARENT_WORKFLOW_ID,
                        EventStoreConstants.WORKFLOW_ID,
                        EventStoreConstants.DIRECTION,
                        EventStoreConstants.START_TIMESTAMP,
                        EventStoreConstants.FORMAT,
                        EventStoreConstants.CONTEXT},
                new String[]{});

        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        MatchQueryBuilder queryType = QueryBuilders.matchQuery(EventStoreConstants.TYPE, "inboundSplit");
        queryBuilder = queryBuilder.must(queryType);
        queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder, EventStoreConstants.FORMAT, request.getFormat());
        queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder, EventStoreConstants.CONTEXT, request.getContext());
        queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder, EventStoreConstants.CARRIER_SCAC, request.getCarrierScac());
        queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder, EventStoreConstants.BOOKING_NUMBER, request.getBookingNumber());
        queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder, EventStoreConstants.BL_NUMBER, request.getBlNumber());
        if ("failure".equals(request.getStatus())) {
            queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder, EventStoreConstants.STATUS, request.getStatus());
        }
        queryBuilder = QueryBuilderUtil.addDateRange(queryBuilder, EventStoreConstants.START_TIMESTAMP, request.getFromDateTime(),
                request.getToDateTime());
        searchSourceBuilder.query(queryBuilder);
        searchSourceBuilder.sort(EventStoreConstants.START_TIMESTAMP, SortOrder.DESC);
        return searchSourceBuilder;
    }

    public GetWorkflowsResult buildResponse(SearchResult result) {
        List<SearchResult.Hit<WorkflowSummary, Void>> hits = result.getHits(WorkflowSummary.class);
        List<WorkflowSummary> rootWorkflows = hits.stream().map(hit -> hit.source).collect(Collectors.toList());
        return new GetWorkflowsResult(rootWorkflows);
    }
}
