package com.inttra.mercury.txtracking.service;

import com.google.inject.Inject;
import com.inttra.mercury.txtracking.model.Component;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsTextSearchRequest;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
public class TxTrackingService {
    private static final String TX_TRACKING_INDEX = "txtracking";
    private static final String EVENT_STORE_TYPE = "event";
    private static final String SEARCH_ATTRIBUTE_TYPE = "aggregate";
    private final JestClient client;
    private final GetWorkflowsResolver workflowResolver;
    private final GetWorkflowDetailsResolver workflowDetailsResolver;
    private final GetEventDetailsResolver eventDetailsResolver;

    @Inject
    public TxTrackingService(JestClient client) {
        this.client = client;
        this.workflowResolver = new GetWorkflowsResolver();
        this.workflowDetailsResolver = new GetWorkflowDetailsResolver();
        this.eventDetailsResolver = new GetEventDetailsResolver();
    }

    public GetWorkflowsResult getWorkflows(GetWorkflowsRequest getWorkflowsRequest) {
        SearchSourceBuilder searchSourceBuilder = workflowResolver.buildESRequestToGetWorkflowList(getWorkflowsRequest);
        SearchResult results = invoke(searchSourceBuilder, SEARCH_ATTRIBUTE_TYPE);
        return workflowResolver.buildResponse(results);
    }

    public GetWorkflowsResult getWorkflowsByFullText(GetWorkflowsTextSearchRequest getWorkflowsTextSearchRequest) {
        SearchSourceBuilder searchSourceBuilder = workflowResolver.buildESRequestToGetWorkflowListFullTextSearch(getWorkflowsTextSearchRequest);
        SearchResult results = invoke(searchSourceBuilder, SEARCH_ATTRIBUTE_TYPE);
        return workflowResolver.buildResponse(results);
    }

    public GetWorkflowDetailsResult getWorkflowDetails(GetWorkflowDetailsRequest request) {
        GetWorkflowDetailsResult workflowDetailsResult = new GetWorkflowDetailsResult();

        GetWorkflowsResult workflowSummaryResult = getWorkflowSummary(request);

        if (workflowSummaryResult.getWorkflows() == null || workflowSummaryResult.getWorkflows().size() == 0) {
            return workflowDetailsResult;
        }
        Map workflowSummaryMap = (Map) workflowSummaryResult.getWorkflows().get(0);

        SearchSourceBuilder searchSourceBuilder = workflowDetailsResolver.buildESRequestToGetWorkflowDetails(request);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        List<Component> res = workflowDetailsResolver.buildGetWorkflowDetails(results);

        workflowSummaryMap.put("components", res);
        workflowDetailsResult.setWorkflow(workflowSummaryMap);
        return workflowDetailsResult;
    }

    private GetWorkflowsResult getWorkflowSummary(GetWorkflowDetailsRequest request) {
        final MultivaluedMap<String, String> multiMap = new MultivaluedHashMap<>();
        multiMap.add("workflowId", request.getWorkflowId());
        GetWorkflowsRequest getWorkflowsRequest = new GetWorkflowsRequest(multiMap);
        return getWorkflows(getWorkflowsRequest);
    }

    public Map getEventDetails(String id) {
        SearchSourceBuilder searchSourceBuilder = eventDetailsResolver.buildESRequestToGetEventDetails(id);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        return eventDetailsResolver.buildResponse(results);
    }

    private SearchResult invoke(SearchSourceBuilder searchSourceBuilder, String type) {
        Search search = new Search.Builder(searchSourceBuilder.toString())
                .addIndex(getIndexNamePattern())
                .addType(type)
                .build();
        try {
            return client.execute(search);
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }

    private String getIndexNamePattern() {
        return TX_TRACKING_INDEX + "-*";
    }

}
