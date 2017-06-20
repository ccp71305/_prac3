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
import java.util.HashMap;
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
        boolQuery.must(QueryBuilders.matchQuery(EventStoreConstants.TYPE,
                EventStoreConstants.START_WORKFLOW_TYPE_VAL));
        searchSourceBuilder.query(boolQuery);
        return searchSourceBuilder;
    }

    public GetChildWorkflowsResult buildGetChildWorkflowsResult(SearchResult result) {
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        List<WorkflowSummary> list = hits.stream()
                .map(this::createWorkflowSummary)
                .collect(Collectors.toList());
        list.sort(new WorkflowSummaryComparator());
        return new GetChildWorkflowsResult(list);
    }

    private WorkflowSummary createWorkflowSummary(SearchResult.Hit<Map, Void> hit) {
        WorkflowSummary workflowSummary = new WorkflowSummary();
        workflowSummary.setWorkflowId((String) hit.source.get(EventStoreConstants.WORKFLOW_ID));
        workflowSummary.setParentWorkflowId((String) hit.source.get(EventStoreConstants.PARENT_WORKFLOW_ID));
        workflowSummary.setStartTimestamp((String) hit.source.get(EventStoreConstants.START_TIMESTAMP));
        return workflowSummary;
    }

    private WorkflowSummary createWorkflowSummaryWithFormat(SearchResult.Hit<Map, Void> hit) {
        WorkflowSummary ws = new WorkflowSummary();
        ws.setWorkflowId((String) hit.source.get(EventStoreConstants.WORKFLOW_ID));
        ws.setFormat((String) ((Map) hit.source.get("format")).get("format"));
        ws.setDirection((String) ((Map) hit.source.get("format")).get("directionCode"));
        ws.setContext((String) ((Map) hit.source.get("format")).get("contextCode"));
        return ws;
    }

    public GetChildWorkflowsResult buildGetChildWorkflowsResultWithFormat(SearchResult result) {
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        List<WorkflowSummary> list = hits.stream().map(this::createWorkflowSummaryWithFormat)
                .collect(Collectors.toList());
        return new GetChildWorkflowsResult(list);
    }

    public SearchSourceBuilder buildSourceBuilderToFormatDetails(List<String> workflowIds) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{"workflowId",
                        "format.format", "format.directionCode", "format.contextCode"},
                new String[]{});
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        String[] rIds = workflowIds.toArray(new String[workflowIds.size()]);
        boolQuery.filter(QueryBuilders.termsQuery("workflowId", rIds));
        searchSourceBuilder.query(boolQuery);
        return searchSourceBuilder;
    }

    public SearchSourceBuilder buildRequestToGetOutboundFileName(List<String> workflowIds) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{"workflowId",
                        "tokens.deliveryFileName"},
                new String[]{});
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        String[] rIds = workflowIds.toArray(new String[workflowIds.size()]);
        boolQuery.filter(QueryBuilders.termsQuery("workflowId", rIds));
        boolQuery.must(QueryBuilders.matchQuery("component", "distributor"));
        boolQuery.must(QueryBuilders.matchQuery("type", "closeRun"));
        searchSourceBuilder.query(boolQuery);
        return searchSourceBuilder;
    }

    public Map<String, String> buildResultOutboundFileName(SearchResult results) {
        List<SearchResult.Hit<Map, Void>> hits = results.getHits(Map.class);
        Map<String, String> map = new HashMap();
        for (SearchResult.Hit<Map, Void> hit : hits) {
            map.put((String) hit.source.get(EventStoreConstants.WORKFLOW_ID),
                    (String) ((Map) hit.source.get("tokens")).get("deliveryFileName"));

        }
        return map;
    }

    public SearchSourceBuilder buildRequestToGetInboundFileName(String rootWorkflowId) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.fetchSource(new String[]{"workflowId",
                        "metaData.projections.pickupFileName"},
                new String[]{});
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.filter(QueryBuilders.termsQuery("workflowId", rootWorkflowId));
        boolQuery.must(QueryBuilders.matchQuery("component", "dispatcher"));
        boolQuery.must(QueryBuilders.matchQuery("type", "closeRun"));
        searchSourceBuilder.query(boolQuery);
        return searchSourceBuilder;
    }

    public String buildResultInboundFileName(SearchResult results) {
        List<SearchResult.Hit<Map, Void>> hits = results.getHits(Map.class);
        SearchResult.Hit<Map, Void> hit = (SearchResult.Hit<Map, Void>) hits.get(0);
        Map metaData = (Map) hit.source.get("metaData");
        Map projections = (Map) metaData.get("projections");
        return (String) projections.get("pickupFileName");
    }

}

