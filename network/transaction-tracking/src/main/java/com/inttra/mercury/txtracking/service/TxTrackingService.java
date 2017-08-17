package com.inttra.mercury.txtracking.service;

import com.google.inject.Inject;
import com.inttra.mercury.txtracking.model.GetChildWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetRootWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetRootWorkflowsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.IOException;

@Slf4j
public class TxTrackingService {
    private static final String TX_TRACKING_INDEX = "txtracking";
    private static final String EVENT_STORE_TYPE = "eventstore";
    private static final String SEARCH_ATTRIBUTE_TYPE = "aggregate";
    private final JestClient client;
    private final GetRootWorkflowsResolver rootWorkflowResolver;
    private final GetWorkflowsResolver workflowResolver;
    private final GetChildWorkflowsResolver childWorkflowResolver;
    private final GetWorkflowDetailsResolver workflowDetailsResolver;

    @Inject
    public TxTrackingService(JestClient client) {
        this.client = client;
        this.rootWorkflowResolver = new GetRootWorkflowsResolver();
        this.workflowResolver = new GetWorkflowsResolver();
        this.childWorkflowResolver = new GetChildWorkflowsResolver();
        this.workflowDetailsResolver = new GetWorkflowDetailsResolver();
    }

    public GetRootWorkflowsResult getRootWorkflows(GetRootWorkflowsRequest request) {
        SearchSourceBuilder searchSourceBuilder = rootWorkflowResolver.buildESRequest(request);
        SearchResult results = invoke(searchSourceBuilder, SEARCH_ATTRIBUTE_TYPE);
        return rootWorkflowResolver.buildResponse(results);
    }

    public GetWorkflowsResult getWorkflows(GetWorkflowsRequest request) {
        SearchSourceBuilder searchSourceBuilder = workflowResolver.buildESRequestToGetWorkflowList(request);
        SearchResult results = invoke(searchSourceBuilder, SEARCH_ATTRIBUTE_TYPE);
        return workflowResolver.buildResponse(results);
    }


    public GetWorkflowsResult getChildWorkflows(GetChildWorkflowsRequest request) {
        SearchSourceBuilder searchSourceBuilder = childWorkflowResolver.buildESRequestGetChildWorkflows(request);
        SearchResult results = invoke(searchSourceBuilder, SEARCH_ATTRIBUTE_TYPE);
        return childWorkflowResolver.buildResponse(results);
    }


    public GetWorkflowDetailsResult getWorkflowDetails(GetWorkflowDetailsRequest request) {
        SearchSourceBuilder searchSourceBuilder = workflowDetailsResolver.buildESRequestToGetWorkflowDetails(request);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        GetWorkflowDetailsResult result = workflowDetailsResolver.buildGetWorkflowDetails(results);
        result.getWorkflow().setWorkflowId(request.getWorkflowId());
        return result;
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
