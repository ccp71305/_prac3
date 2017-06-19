package com.inttra.mercury.txtracking.service;

import com.google.inject.Inject;
import com.inttra.mercury.txtracking.model.*;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class TxTrackingService {
    private static final String TX_TRACKING_INDEX = "txtracking";
    private static final String INTEGRATION_PROFILE_TYPE = "integrationprofile";
    private static final String EVENT_STORE_TYPE = "eventstore";
    private final JestClient client;
    private final GetRootWorkflowsResolver rootWorkflowResolver;
    private final GetChildWorkflowsResolver childWorkflowResolver;
    private final GetWorkflowDetailsResolver workflowDetailsResolver;

    @Inject
    public TxTrackingService(JestClient client) {
        this.client = client;
        this.rootWorkflowResolver = new GetRootWorkflowsResolver();
        this.childWorkflowResolver = new GetChildWorkflowsResolver();
        this.workflowDetailsResolver = new GetWorkflowDetailsResolver();
    }

    public GetRootWorkflowsResult getRootWorkflows(GetRootWorkflowsRequest request) {
        if (request.getIntegrationProfileName() != null) {
            setIntegrationProfileId(request);
        }
        SearchSourceBuilder searchSourceBuilder = rootWorkflowResolver.buildESRequestToGetRootWorkflowList(request);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        List<String> rootWorkflowIds = rootWorkflowResolver.buildRootWorkflowIdList(results);
        return populateRootWorkflowsDetails(rootWorkflowIds);
    }

    private void setIntegrationProfileId(GetRootWorkflowsRequest request) {
        SearchSourceBuilder searchSourceBuilder = rootWorkflowResolver
                .buildESRequestToGetIntegrationProfileId(request.getIntegrationProfileName());
        try {
            SearchResult result = invoke(searchSourceBuilder, INTEGRATION_PROFILE_TYPE);
            request.setIntegrationProfileId(String.valueOf(rootWorkflowResolver.getIntegrationProfileId(result)));
        } catch (Exception e) {
            request.setIntegrationProfileId("NA");
        }
    }

    private GetRootWorkflowsResult populateRootWorkflowsDetails(List<String> list) {
        if (list.isEmpty()) {
            return new GetRootWorkflowsResult(Collections.EMPTY_LIST);
        }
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
                    rootWorkflowWithTimestamp
                            .setIntegrationProfileName(rootWorkflowWithIPName.getIntegrationProfileName());
                }
            }
        }
        return resultWithTimestamp;
    }

    public GetRootWorkflowsResult getRootWorkflowTimeStamps(List<String> rootWorkflowIds) {
        SearchSourceBuilder searchSourceBuilder = rootWorkflowResolver
                .buildESRequestToGetRootWorkflowTimeStamp(rootWorkflowIds);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        return rootWorkflowResolver.buildGetRootWorkflowsResultWithTimestamp(results);
    }

    public GetRootWorkflowsResult getRootWorkflowIntegrationProfileName(List<String> rootWorkflowIds) {
        SearchSourceBuilder searchSourceBuilder = rootWorkflowResolver
                .buildESRequestToGetIntegrationProfileName(rootWorkflowIds);
        SearchResult results = invoke(searchSourceBuilder, INTEGRATION_PROFILE_TYPE);
        return rootWorkflowResolver.buildGetRootWorkflowsResultWithIntegrationProfileName(results);
    }

    private Map<String, String> getOutboundFileName(List<String> workflowIds) {
        SearchSourceBuilder searchSourceBuilder = childWorkflowResolver.buildRequestToGetOutboundFileName(workflowIds);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        Map<String, String> map = childWorkflowResolver.buildResultOutboundFileName(results);
        return map;
    }

    private String getInboundFileName(String rootWorkflowId) {
        SearchSourceBuilder searchSourceBuilder2 = childWorkflowResolver
                .buildRequestToGetInboundFileName(rootWorkflowId);
        SearchResult results = invoke(searchSourceBuilder2, EVENT_STORE_TYPE);
        String pickupFile = childWorkflowResolver.buildResultInboundFileName(results);
        return pickupFile;
    }


    public GetChildWorkflowsResult getChildWorkflows(GetChildWorkflowsRequest request) {
        SearchSourceBuilder searchSourceBuilder = childWorkflowResolver.buildESRequestGetChildWorkflows(request);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        GetChildWorkflowsResult childWorkflowsResult = childWorkflowResolver.buildGetChildWorkflowsResult(results);
        if (childWorkflowsResult.getWorkflowIds().isEmpty()) {
            return new GetChildWorkflowsResult(Collections.EMPTY_LIST);
        }
        populateWorkflowFormat(childWorkflowsResult);
        populateWorkflowOutboundFileName(childWorkflowsResult);
        populateWorkflowInboundFileName(childWorkflowsResult, request.getRootWorkflowId());
        return childWorkflowsResult;
    }

    private GetChildWorkflowsResult populateWorkflowFormat(GetChildWorkflowsResult childWorkflowsResult) {
        List<String> workflowIds = childWorkflowsResult.getWorkflowIds().stream()
                .map(x -> x.getWorkflowId()).collect(Collectors.toList());
        SearchSourceBuilder searchSourceBuilderFormat = childWorkflowResolver
                .buildSourceBuilderToFormatDetails(workflowIds);
        SearchResult results = invoke(searchSourceBuilderFormat, "format");
        GetChildWorkflowsResult childWorkflowsWithFormat = childWorkflowResolver
                .buildGetChildWorkflowsResultWithFormat(results);
        return mergeGetChildWorkflowsResult(childWorkflowsResult, childWorkflowsWithFormat);
    }

    private GetChildWorkflowsResult populateWorkflowOutboundFileName(GetChildWorkflowsResult childWorkflowsResult) {
        List<String> workflowIds = childWorkflowsResult.getWorkflowIds().stream()
                .filter(workflow -> "outbound".equals(workflow.getDirection()))
                .map(workflow -> workflow.getWorkflowId()).collect(Collectors.toList());
        Map<String, String> outboundfileNames = getOutboundFileName(workflowIds);
        for (WorkflowSummary workflow : childWorkflowsResult.getWorkflowIds()) {
            workflow.setOutboundFileName(outboundfileNames.get(workflow.getWorkflowId()));
        }
        return childWorkflowsResult;
    }

    private GetChildWorkflowsResult populateWorkflowInboundFileName(GetChildWorkflowsResult childWorkflowsResult,
                                                                    String rootWorkflow) {
        String pickupFileName = getInboundFileName(rootWorkflow);
        for (WorkflowSummary workflow : childWorkflowsResult.getWorkflowIds()) {
            if (workflow.getWorkflowId().equals(rootWorkflow)) {
                workflow.setPickupFileName(pickupFileName);
                workflow.setDirection("inbound");
            }
        }
        return childWorkflowsResult;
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
