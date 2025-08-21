package com.inttra.mercury.txtracking.service;

import com.google.inject.Inject;
import com.inttra.mercury.txtracking.model.Component;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsTextSearchRequest;
import com.inttra.mercury.txtracking.service.elasticsearch.ModuleSearch;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class TxTrackingService {
    private static final String EVENT_STORE_TYPE = "event";
    private static final String SEARCH_ATTRIBUTE_TYPE = "aggregate";
    private final JestClient client;
    private final GetWorkflowsResolver workflowResolver;
    private final GetWorkflowDetailsResolver workflowDetailsResolver;
    private final GetEventDetailsResolver eventDetailsResolver;
    private final IndexPatternBuilder indexPatternBuilder;
    private final Map<ModuleType, ModuleSearch> moduleSearchMap;

    @Inject
    public TxTrackingService(JestClient client,
                             GetWorkflowsResolver workflowResolver,
                             GetWorkflowDetailsResolver workflowDetailsResolver,
                             GetEventDetailsResolver eventDetailsResolver,
                             IndexPatternBuilder indexPatternBuilder,
                             Map<ModuleType, ModuleSearch> moduleSearchMap
    ) {
        this.client = client;
        this.workflowResolver = workflowResolver;
        this.workflowDetailsResolver = workflowDetailsResolver;
        this.eventDetailsResolver = eventDetailsResolver;
        this.indexPatternBuilder = indexPatternBuilder;
        this.moduleSearchMap = moduleSearchMap;
    }

    public GetWorkflowsResult getWorkflows(GetWorkflowsRequest getWorkflowsRequest) {
        SearchSourceBuilder searchSourceBuilder = workflowResolver.buildESRequestToGetWorkflowList(getWorkflowsRequest);
        SearchResult results = invoke(searchSourceBuilder, indexPatternBuilder.getAggIndexNamePattern(), SEARCH_ATTRIBUTE_TYPE);
        return workflowResolver.buildResponse(results);
    }

    public GetWorkflowsResult getWorkflowsByFullText(GetWorkflowsTextSearchRequest getWorkflowsTextSearchRequest) {
        SearchSourceBuilder searchSourceBuilder = workflowResolver.buildESRequestToGetWorkflowListFullTextSearch(getWorkflowsTextSearchRequest);
        SearchResult results = invoke(searchSourceBuilder, indexPatternBuilder.getAggIndexNamePattern(), SEARCH_ATTRIBUTE_TYPE);
        return workflowResolver.buildResponse(results);
    }

    public GetWorkflowDetailsResult getWorkflowDetails(GetWorkflowDetailsRequest request) {
        long st1 = System.currentTimeMillis();
        GetWorkflowDetailsResult workflowDetailsResult = new GetWorkflowDetailsResult();

        GetWorkflowsResult workflowSummaryResult = getWorkflowSummary(request);

        if (workflowSummaryResult.getWorkflows() == null || workflowSummaryResult.getWorkflows().size() == 0) {
            return workflowDetailsResult;
        }
        log.info("GetWorkflowDetails- Time taken for Workflow Summary call :" + (System.currentTimeMillis() - st1));
        Map workflowSummaryMap = (Map) workflowSummaryResult.getWorkflows().get(0);
        long st2 = System.currentTimeMillis();
        SearchSourceBuilder searchSourceBuilder = workflowDetailsResolver.buildESRequestToGetWorkflowDetails(request);
        log.info("GetWorkflowDetails- Time taken for Workflow Detail Request Build :" + (System.currentTimeMillis() - st2));
        long st3 = System.currentTimeMillis();
        SearchResult results = invoke(searchSourceBuilder, indexPatternBuilder.getEventIndexNamePattern((String) workflowSummaryMap.get("startTimestamp")), EVENT_STORE_TYPE);
        LinkedHashMap<String, Object> orderedMap = new LinkedHashMap<>(workflowSummaryMap);
        if (results == null || results.getJsonObject() == null) {
            log.warn("Elasticsearch SearchResult or its JsonObject is null for workflowId: {}", request.getWorkflowId());
            orderedMap.put("components", List.of()); // empty components
            workflowDetailsResult.setWorkflow(orderedMap);
            return workflowDetailsResult;
        }
        List<Component> res = workflowDetailsResolver.buildGetWorkflowDetails(results);
        orderedMap.put("components", res);
        workflowDetailsResult.setWorkflow(orderedMap);
        long st4 = System.currentTimeMillis();
        log.info("GetWorkflowDetails- Time taken for Workflow Detail Response Builder :" + (System.currentTimeMillis() - st4));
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
        SearchResult results = invoke(searchSourceBuilder, indexPatternBuilder.getEventIndexNamePattern(), EVENT_STORE_TYPE);
        return eventDetailsResolver.buildResponse(results);
    }

    private SearchResult invoke(SearchSourceBuilder searchSourceBuilder, String index, String type) {
        Search search = new Search.Builder(searchSourceBuilder.toString())
                .addIndex(index)
                .addType(type)
                .build();
        try {
            return client.execute(search);
        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }



    public GetWorkflowsResult performModuleSearch(ModuleType moduleType, MultivaluedMap<String, String> queryParameters) {
        return (moduleSearchMap.containsKey(moduleType))
                ? moduleSearchMap.get(moduleType).getSearchResults(queryParameters)
                : new GetWorkflowsResult();
    }
}
