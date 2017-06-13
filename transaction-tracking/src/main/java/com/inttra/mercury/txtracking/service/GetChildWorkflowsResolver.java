package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetChildWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetChildWorkflowsResult;
import com.inttra.mercury.txtracking.model.WorkflowSummary;
import io.searchbox.core.SearchResult;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GetChildWorkflowsResolver {

    public SearchSourceBuilder buildESRequestGetChildWorkflows(GetChildWorkflowsRequest request) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{EventStoreConstants.WORKFLOW_ID,
                        EventStoreConstants.PARENT_WORKFLOW_ID,
                        EventStoreConstants.START_TIMESTAMP},
                new String[]{});
        List<MatchQueryBuilder> lst = new ArrayList<MatchQueryBuilder>();
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.matchQuery(EventStoreConstants.ROOT_WORKFLOW_ID,
                request.getRootWorkflowId()));
        boolQuery.mustNot(QueryBuilders.matchQuery(EventStoreConstants.WORKFLOW_ID,
                request.getRootWorkflowId()));
        boolQuery.must(QueryBuilders.matchQuery(EventStoreConstants.TYPE,
                EventStoreConstants.START_WORKFLOW_TYPE_VAL));
        searchSourceBuilder.query(boolQuery);
        return searchSourceBuilder;
    }

    public GetChildWorkflowsResult buildGetChildWorkflowsResult(SearchResult result) {
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        List<WorkflowSummary> list = hits.stream().map(ret ->
                new WorkflowSummary((String) ret.source.get(EventStoreConstants.WORKFLOW_ID),
                        (String) ret.source.get(EventStoreConstants.PARENT_WORKFLOW_ID),
                        "inbound", (String) ret.source.get(EventStoreConstants.START_TIMESTAMP),
                        null, null))
                .collect(Collectors.toList());
        return new GetChildWorkflowsResult(list);
    }

    public GetChildWorkflowsResult buildGetChildWorkflowsResultWithFormat(SearchResult result) {
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        List<WorkflowSummary> list = hits.stream().map(ret ->
                new WorkflowSummary((String) ret.source.get(EventStoreConstants.WORKFLOW_ID),
                        null,
                        (String) ((Map)ret.source.get("format")).get("directionCode"),
                        null,
                        (String) ((Map)ret.source.get("format")).get("format"),
                        (String) ((Map)ret.source.get("format")).get("contextCode")))
                .collect(Collectors.toList());
        return new GetChildWorkflowsResult(list);
    }

    public SearchSourceBuilder buildSourceBuilderToFormatDetails(List<String> workflowIds) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{"workflowId",
                        "format.format",  "format.directionCode",  "format.contextCode"},
                        new String[]{});
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        String[] rIds = workflowIds.toArray(new String[workflowIds.size()]);
        boolQuery.filter(QueryBuilders.termsQuery("workflowId", rIds));
        searchSourceBuilder.query(boolQuery);
        return searchSourceBuilder;
    }

}

