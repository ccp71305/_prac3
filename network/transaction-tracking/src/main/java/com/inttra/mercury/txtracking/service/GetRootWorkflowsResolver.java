package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetRootWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetRootWorkflowsResult;
import com.inttra.mercury.txtracking.model.RootWorkflowSummary;
import io.searchbox.core.SearchResult;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import java.util.List;
import java.util.stream.Collectors;

public class GetRootWorkflowsResolver {
    public SearchSourceBuilder buildESRequest(GetRootWorkflowsRequest request) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(10);
        searchSourceBuilder.fetchSource(new String[]{EventStoreConstants.ROOT_WORKFLOW_ID,
                        EventStoreConstants.INTEGRATION_PROFILE_NAME,
                        EventStoreConstants.START_TIMESTAMP},
                new String[]{});

        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();

        MatchQueryBuilder queryType = QueryBuilders.matchQuery(EventStoreConstants.TYPE + EventStoreConstants.KEYWORD, "root");
        queryBuilder = queryBuilder.must(queryType);
        queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder,
                EventStoreConstants.INBOUND_FILE_NAME + EventStoreConstants.KEYWORD, request.getInboundFilename());
        queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder,
                EventStoreConstants.EDI_ID + EventStoreConstants.KEYWORD, request.getEdiId());
        queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder,
                EventStoreConstants.INTERCHANGE_CONTROL_REF_NUMBER + EventStoreConstants.KEYWORD, request.getInterchangeControlNumber());
        queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder,
                EventStoreConstants.INTEGRATION_PROFILE_NAME + EventStoreConstants.KEYWORD, request.getIntegrationProfileName());

        if ("failure".equals(request.getStatus())) {
            MatchQueryBuilder queryFailureStatus = QueryBuilders.matchQuery(
                    EventStoreConstants.STATUS + EventStoreConstants.KEYWORD, "failure");
            queryBuilder = queryBuilder.must(queryFailureStatus);
        }

        queryBuilder = QueryBuilderUtil.addDateRange(queryBuilder, EventStoreConstants.START_TIMESTAMP, request.getFromDateTime(),
                request.getToDateTime());
        searchSourceBuilder.query(queryBuilder);
        searchSourceBuilder.sort(EventStoreConstants.START_TIMESTAMP, SortOrder.DESC);
        return searchSourceBuilder;
    }

    public GetRootWorkflowsResult buildResponse(SearchResult result) {
        List<SearchResult.Hit<RootWorkflowSummary, Void>> hits = result.getHits(RootWorkflowSummary.class);
        List<RootWorkflowSummary> rootWorkflows = hits.stream().map(hit -> hit.source).collect(Collectors.toList());
        return new GetRootWorkflowsResult(rootWorkflows);
    }
}
