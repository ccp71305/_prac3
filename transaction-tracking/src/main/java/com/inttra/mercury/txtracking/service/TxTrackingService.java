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
    private JestClient client;
    private static final String TX_TRACKING_INDEX = "txtracking";
    private static final String INTEGRATION_PROFILE_TYPE = "integrationprofile";
    private static final String EVENT_STORE_TYPE = "eventstore";

    @Inject
    public TxTrackingService(JestClient client) {
        this.client = client;
    }

    public GetRootWorkflowsResult getRootWorkflows(GetRootWorkflowsRequest request) throws Exception {
        GetRootWorkflowsResolver resolver = new GetRootWorkflowsResolver();
        if(request.getIntegrationProfileName() != null){
            SearchSourceBuilder searchSourceBuilder = resolver
                    .buildESRequestToGetIntegrationProfileId(request.getIntegrationProfileName());
            try {
                SearchResult result = invoke(searchSourceBuilder, INTEGRATION_PROFILE_TYPE);
                request.setIntegrationProfileId(String.valueOf(resolver.getIntegrationProfileId(result)));
            } catch (Exception e) {
                request.setIntegrationProfileId("NA");
            }
        }

        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetRootWorkflowList(request);
        SearchResult results = invoke(searchSourceBuilder, EVENT_STORE_TYPE);
        List<String> lst = resolver.buildRootWorkflowIdList(results);
        GetRootWorkflowsResult resultWithTimestamp = getRootWorkflowByIdToGetTimeStamp(lst);
        GetRootWorkflowsResult resultWithIntegrationProfileName = getRootWorkflowByIdToGetIP(lst);
        return merge(resultWithIntegrationProfileName,resultWithIntegrationProfileName);
    }

    //TODO:Refactor
    private GetRootWorkflowsResult merge(GetRootWorkflowsResult resultWithTimestamp,
                                         GetRootWorkflowsResult resultWithIntegrationProfileName){
        for(RootWorkflowSummary rwSummary1 : resultWithTimestamp.getRootWorkflows()){
            for(RootWorkflowSummary rwSummary2 : resultWithIntegrationProfileName.getRootWorkflows()){
                if(rwSummary1.getRootWorkflowId().equals(rwSummary2.getRootWorkflowId()) ){
                    rwSummary1.setIntegrationProfileName(rwSummary2.getIntegrationProfileName());
                }
            }
        }
        return resultWithTimestamp;
    }



    public GetRootWorkflowsResult getRootWorkflowByIdToGetTimeStamp(List<String> rootWorkflowIds) throws Exception {
        GetRootWorkflowsResolver resolver = new GetRootWorkflowsResolver();
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetRootWorkflowTimeStamp(rootWorkflowIds);
        SearchResult results = null;
        results = invoke(searchSourceBuilder,EVENT_STORE_TYPE);
        return resolver.buildGetRootWorkflowsResultWithTimestamp(results);
    }

    public GetRootWorkflowsResult getRootWorkflowByIdToGetIP(List<String> rootWorkflowIds) throws Exception {
        GetRootWorkflowsResolver resolver = new GetRootWorkflowsResolver();
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestToGetIntegrationProfileName(rootWorkflowIds);
        SearchResult results = null;
        results = invoke(searchSourceBuilder, INTEGRATION_PROFILE_TYPE);
        return resolver.buildGetRootWorkflowsResultWithIntegrationProfileName(results);
    }


    public GetChildWorkflowsResult getChildWorkflows(GetChildWorkflowsRequest request) throws Exception {
        GetChildWorkflowsResolver resolver = new GetChildWorkflowsResolver();
        SearchSourceBuilder searchSourceBuilder = resolver.buildESRequestGetChildWorkflows(request);
        SearchResult results = invoke(searchSourceBuilder, "eventstore");
        GetChildWorkflowsResult result1 =  resolver.buildGetChildWorkflowsResult(results);
        List<String> list = result1.getWorkflowIds().stream()
                            .map(x -> x.getWorkflowId()).collect(Collectors.toList());

        SearchSourceBuilder searchSourceBuilderFormat = resolver.buildSourceBuilderToFormatDetails(list);
        results = invoke(searchSourceBuilderFormat, "format"); //WHY is this needed?
        GetChildWorkflowsResult result2 =  resolver.buildGetChildWorkflowsResultWithFormat(results);
        return mergeGetChildWorkflowsResult(result1,result2);
    }

    //TODO:Refactor
    private GetChildWorkflowsResult mergeGetChildWorkflowsResult(GetChildWorkflowsResult result1,
                                                                 GetChildWorkflowsResult result2){
        for(WorkflowSummary wSummary1 : result1.getWorkflowIds()){
            for(WorkflowSummary wSummary2 : result2.getWorkflowIds()){
                if(wSummary1.getWorkflowId().equals(wSummary2.getWorkflowId()) ){
                    wSummary1.setFormat(wSummary2.getFormat());
                    wSummary1.setDirection(wSummary2.getDirection());
                    wSummary1.setContext(wSummary2.getContext());
                }
            }
        }
        return result1;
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

    private String getIndexNamePattern(){
        return TX_TRACKING_INDEX + "-*";
    }

}
