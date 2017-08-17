package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetChildWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.WorkflowSummary;
import io.searchbox.core.SearchResult;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.util.List;
import java.util.stream.Collectors;

public class GetChildWorkflowsResolver {
    public SearchSourceBuilder buildESRequestGetChildWorkflows(GetChildWorkflowsRequest request) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{EventStoreConstants.WORKFLOW_ID,
                        EventStoreConstants.PARENT_WORKFLOW_ID,
                        EventStoreConstants.DIRECTION,
                        EventStoreConstants.START_TIMESTAMP,
                        EventStoreConstants.FORMAT,
                        EventStoreConstants.CONTEXT,
                        EventStoreConstants.DIRECTION,
                        EventStoreConstants.INBOUND_FILE_NAME,
                        EventStoreConstants.DELIVERY_FILE_NAME},
                new String[]{});
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.matchQuery(EventStoreConstants.ROOT_WORKFLOW_ID,
                request.getRootWorkflowId()));
        searchSourceBuilder.query(boolQuery);
        return searchSourceBuilder;
    }

    public GetWorkflowsResult buildResponse(SearchResult result) {
        List<SearchResult.Hit<WorkflowSummary, Void>> hits = result.getHits(WorkflowSummary.class);
        List<WorkflowSummary> rootWorkflows = hits.stream().map(hit -> hit.source).collect(Collectors.toList());
        return new GetWorkflowsResult(rootWorkflows);
    }
}

