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
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
public class TxTrackingService {
    private static final String TX_TRACKING_EVENT_INDEX = "txtrack-event";
    private static final String TX_TRACKING_AGG_INDEX = "txtrack-agg";
    private static final String EVENT_STORE_TYPE = "event";
    private static final String SEARCH_ATTRIBUTE_TYPE = "aggregate";
    private final JestClient client;
    private final GetWorkflowsResolver workflowResolver;
    private final GetWorkflowDetailsResolver workflowDetailsResolver;
    private final GetEventDetailsResolver eventDetailsResolver;

    @Inject
    public TxTrackingService(JestClient client,
                             GetWorkflowsResolver workflowResolver,
                             GetWorkflowDetailsResolver workflowDetailsResolver,
                             GetEventDetailsResolver eventDetailsResolver
    ) {
        this.client = client;
        this.workflowResolver = workflowResolver;
        this.workflowDetailsResolver = workflowDetailsResolver;
        this.eventDetailsResolver = eventDetailsResolver;
    }

    public GetWorkflowsResult getWorkflows(GetWorkflowsRequest getWorkflowsRequest) {
        SearchSourceBuilder searchSourceBuilder = workflowResolver.buildESRequestToGetWorkflowList(getWorkflowsRequest);
        SearchResult results = invoke(searchSourceBuilder, getAggIndexNamePattern(), SEARCH_ATTRIBUTE_TYPE);
        return workflowResolver.buildResponse(results);
    }

    public GetWorkflowsResult getWorkflowsByFullText(GetWorkflowsTextSearchRequest getWorkflowsTextSearchRequest) {
        SearchSourceBuilder searchSourceBuilder = workflowResolver.buildESRequestToGetWorkflowListFullTextSearch(getWorkflowsTextSearchRequest);
        SearchResult results = invoke(searchSourceBuilder, getAggIndexNamePattern(), SEARCH_ATTRIBUTE_TYPE);
        return workflowResolver.buildResponse(results);
    }

    public GetWorkflowDetailsResult getWorkflowDetails(GetWorkflowDetailsRequest request) {
        long st1=System.currentTimeMillis();
        GetWorkflowDetailsResult workflowDetailsResult = new GetWorkflowDetailsResult();

        GetWorkflowsResult workflowSummaryResult = getWorkflowSummary(request);

        if (workflowSummaryResult.getWorkflows() == null || workflowSummaryResult.getWorkflows().size() == 0) {
            return workflowDetailsResult;
        }
        log.info("GetWorkflowDetails- Time taken for Workflow Summary call :" + (System.currentTimeMillis() - st1));
        Map workflowSummaryMap = (Map) workflowSummaryResult.getWorkflows().get(0);
        long st2=System.currentTimeMillis();
        SearchSourceBuilder searchSourceBuilder = workflowDetailsResolver.buildESRequestToGetWorkflowDetails(request);
        log.info("GetWorkflowDetails- Time taken for Workflow Detail Request Build :" + (System.currentTimeMillis() - st2));
        long st3=System.currentTimeMillis();
        SearchResult results = invoke(searchSourceBuilder, getEventIndexNamePattern((String) workflowSummaryMap.get("startTimestamp")), EVENT_STORE_TYPE);
        log.info("GetWorkflowDetails- Time taken for Workflow Detail Call :" + (System.currentTimeMillis() - st3));
        long st4=System.currentTimeMillis();
        List<Component> res = workflowDetailsResolver.buildGetWorkflowDetails(results);

        LinkedHashMap orderedMap = new LinkedHashMap();
        orderedMap.putAll(workflowSummaryMap);
        orderedMap.put("components", res);
        workflowDetailsResult.setWorkflow(orderedMap);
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
        SearchResult results = invoke(searchSourceBuilder, getEventIndexNamePattern(), EVENT_STORE_TYPE);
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

    private String getEventIndexNamePattern() {
        return TX_TRACKING_EVENT_INDEX + "-*";
    }

    private String getEventIndexNamePattern(String workflowDateTime) {
        if (workflowDateTime != null) {
            String[] workflowDateStr = workflowDateTime.split("\\s+");
            LocalDate workflowDate = LocalDate.parse(workflowDateStr[0]);
            LocalDate today = LocalDate.now();
            long numOfDaysBetween = ChronoUnit.DAYS.between(workflowDate, today);
            if (numOfDaysBetween < 7) {
                return getConcatDatePatterns(workflowDate, numOfDaysBetween);
            }
        }
        return TX_TRACKING_EVENT_INDEX + "-*";
    }

    private String getConcatDatePatterns(LocalDate startDate, long numOfDaysBetween) {
        List datePatterns = IntStream.iterate(0, i -> i + 1)
                .limit(numOfDaysBetween + 1)
                .mapToObj(i -> TX_TRACKING_EVENT_INDEX + "-" + startDate.plusDays(i))
                .collect(Collectors.toList());
        return String.join(",", datePatterns);
    }

    private String getAggIndexNamePattern() {
        return TX_TRACKING_AGG_INDEX + "-*";
    }
}
