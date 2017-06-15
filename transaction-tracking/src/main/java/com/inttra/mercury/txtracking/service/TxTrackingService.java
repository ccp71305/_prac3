package com.inttra.mercury.txtracking.service;

import com.google.inject.Inject;
import com.inttra.mercury.txtracking.model.*;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class TxTrackingService {
    private static final String TX_TRACKING_INDEX = "txtracking";
    private static final String INTEGRATION_PROFILE_TYPE = "integrationprofile";
    private static final String EVENT_STORE_TYPE = "eventstore";
    private final JestClient client;

    @Inject
    public TxTrackingService(JestClient client) {
        this.client = client;
    }

    public GetRootWorkflowsResult getRootWorkflows(GetRootWorkflowsRequest request) throws Exception {
        GetRootWorkflowsResolver resolver = new GetRootWorkflowsResolver();
        if (request.getIntegrationProfileName() != null) {
            setIntegrationProfileId(request, resolver);
        }
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetRootWorkflowList(request);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        List<String> rootWorkflowIds = resolver.buildRootWorkflowIdList(results);
        return populateRootWorkflowsDetails(rootWorkflowIds);
    }

    private void setIntegrationProfileId(GetRootWorkflowsRequest request, GetRootWorkflowsResolver resolver) {
        SearchSourceBuilder searchSourceBuilder = resolver
                .buildESRequestToGetIntegrationProfileId(request.getIntegrationProfileName());
        try {
            SearchResult result = invoke(searchSourceBuilder, INTEGRATION_PROFILE_TYPE);
            request.setIntegrationProfileId(String.valueOf(resolver.getIntegrationProfileId(result)));
        } catch (Exception e) {
            request.setIntegrationProfileId("NA");
        }
    }

    private GetRootWorkflowsResult populateRootWorkflowsDetails(List<String> list) throws Exception {
        GetRootWorkflowsResult resultWithTimestamp = getRootWorkflowTimeStamps(list);
        GetRootWorkflowsResult resultWithIntegrationProfileName = getRootWorkflowIntegrationProfileName(list);
        return merge(resultWithTimestamp, resultWithIntegrationProfileName);
    }

    //TODO:Refactor
    private GetRootWorkflowsResult merge(GetRootWorkflowsResult resultWithTimestamp,
                                         GetRootWorkflowsResult resultWithIntegrationProfileName) {
        for (RootWorkflowSummary rootWorkflowWithTimestamp : resultWithTimestamp.getRootWorkflows()) {
            for (RootWorkflowSummary rootWorkflowWithIPName : resultWithIntegrationProfileName.getRootWorkflows()) {
                if (rootWorkflowWithTimestamp.getRootWorkflowId().equals(rootWorkflowWithIPName.getRootWorkflowId())) {
                    rootWorkflowWithTimestamp.setIntegrationProfileName(rootWorkflowWithIPName.getIntegrationProfileName());
                }
            }
        }
        return resultWithTimestamp;
    }

    public GetRootWorkflowsResult getRootWorkflowTimeStamps(List<String> rootWorkflowIds) throws Exception {
        GetRootWorkflowsResolver resolver = new GetRootWorkflowsResolver();
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetRootWorkflowTimeStamp(rootWorkflowIds);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        return resolver.buildGetRootWorkflowsResultWithTimestamp(results);
    }

    public GetRootWorkflowsResult getRootWorkflowIntegrationProfileName(List<String> rootWorkflowIds) throws Exception {
        GetRootWorkflowsResolver resolver = new GetRootWorkflowsResolver();
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetIntegrationProfileName(rootWorkflowIds);
        SearchResult results = invoke(searchSourceBuilder, INTEGRATION_PROFILE_TYPE);
        return resolver.buildGetRootWorkflowsResultWithIntegrationProfileName(results);
    }

    public GetChildWorkflowsResult getChildWorkflows(GetChildWorkflowsRequest request) throws Exception {
        GetChildWorkflowsResolver resolver = new GetChildWorkflowsResolver();
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestGetChildWorkflows(request);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        GetChildWorkflowsResult childWorkflowsResult = resolver.buildGetChildWorkflowsResult(results);
        return populateWorkflowFormat(resolver, childWorkflowsResult);
    }

    private GetChildWorkflowsResult populateWorkflowFormat(GetChildWorkflowsResolver resolver,
                                                           GetChildWorkflowsResult childWorkflowsResult)
            throws Exception {
        List<String> workflowIds = childWorkflowsResult.getWorkflowIds().stream()
                .map(x -> x.getWorkflowId()).collect(Collectors.toList());
        SearchSourceBuilder searchSourceBuilderFormat = resolver.buildSourceBuilderToFormatDetails(workflowIds);
        SearchResult results = invoke(searchSourceBuilderFormat, "format");
        GetChildWorkflowsResult childWorkflowsWithFormat = resolver.buildGetChildWorkflowsResultWithFormat(results);
        return mergeGetChildWorkflowsResult(childWorkflowsResult, childWorkflowsWithFormat);
    }

    //TODO:Refactor
    private GetChildWorkflowsResult mergeGetChildWorkflowsResult(GetChildWorkflowsResult childWorkflowsResult,
                                                                 GetChildWorkflowsResult childWorkflowsWithFormat) {
        for (WorkflowSummary workflow : childWorkflowsResult.getWorkflowIds()) {
            for (WorkflowSummary workflowWithFormat : childWorkflowsWithFormat.getWorkflowIds()) {
                if (workflow.getWorkflowId().equals(workflowWithFormat.getWorkflowId())) {
                    workflow.setFormat(workflowWithFormat.getFormat());
                    workflow.setDirection(workflowWithFormat.getDirection());
                    workflow.setContext(workflowWithFormat.getContext());
                }
            }
        }
        return childWorkflowsResult;
    }

    public GetWorkflowDetailsResult getWorkflowDetails(GetWorkflowDetailsRequest request) throws Exception {
        GetWorkflowDetailsResolver resolver = new GetWorkflowDetailsResolver();
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetWorkflowDetails(request);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        GetWorkflowDetailsResult result = resolver.buildGetWorkflowDetails(results);
        result.getWorkflow().setWorkflowId(request.getWorkflowId());
        return result;
    }

    private SearchResult invoke(SearchSourceBuilder searchSourceBuilder, String type) throws IOException {
        Search search = new Search.Builder(searchSourceBuilder.toString())
                .addIndex(getIndexNamePattern())
                .addType(type)
                .build();
        return client.execute(search);
    }

    private String getIndexNamePattern() {
        return TX_TRACKING_INDEX + "-*";
    }

}
