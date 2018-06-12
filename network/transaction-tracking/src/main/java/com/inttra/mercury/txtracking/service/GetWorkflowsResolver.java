package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsTextSearchRequest;
import io.searchbox.core.SearchResult;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MultiMatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import javax.ws.rs.core.MultivaluedMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class GetWorkflowsResolver {
    private static final String FROM_DATE_TIME = "fromDateTime";
    private static final String TO_DATE_TIME = "toDateTime";
    private static final String FROM = "from";
    private static final String SIZE = "size";
    private static final List<String> STATIC_FIELDS = Arrays.asList(FROM_DATE_TIME, TO_DATE_TIME, EventStoreConstants.WORKFLOW_ID, FROM, SIZE);
    private static final String[] EXCLUDE_FIELDS = new String[]{"es_metadata_id", "dropOffQueue", "nextRetry"};

    SearchSourceBuilder buildESRequestToGetWorkflowList(GetWorkflowsRequest getWorkflowsRequest) {
        MultivaluedMap<String, String> queryParams = getWorkflowsRequest.getQueryParams();

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        if (queryParams.containsKey(SIZE) && StringUtils.isNumeric(queryParams.getFirst(SIZE))) {
            searchSourceBuilder.size(Integer.parseInt(queryParams.getFirst(SIZE)));
        } else {
            searchSourceBuilder.size(10);
        }

        if (queryParams.containsKey(FROM) && StringUtils.isNumeric(queryParams.getFirst(FROM))) {
            searchSourceBuilder.from(Integer.parseInt(queryParams.getFirst(FROM)));
        } else {
            searchSourceBuilder.from(0);
        }

        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        searchSourceBuilder.fetchSource(new String[]{}, EXCLUDE_FIELDS);

        addDynamicQueryParams(queryParams, queryBuilder);
        addStaticQueryParams(queryParams, queryBuilder);

        searchSourceBuilder.query(queryBuilder);
        searchSourceBuilder.sort(EventStoreConstants.START_TIMESTAMP, SortOrder.DESC);
        return searchSourceBuilder;
    }

    private void addDynamicQueryParams(MultivaluedMap<String, String> queryParams, BoolQueryBuilder queryBuilder) {
        for (String theKey : queryParams.keySet())
            if (!STATIC_FIELDS.contains(theKey)) {
                queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder,
                        theKey + EventStoreConstants.KEYWORD, queryParams.getFirst(theKey));
            }
    }

    private void addStaticQueryParams(MultivaluedMap<String, String> queryParams, BoolQueryBuilder queryBuilder) {
        String fromDateTime = queryParams.getFirst(FROM_DATE_TIME);
        String toDateTime = queryParams.getFirst(TO_DATE_TIME);
        if (queryParams.containsKey(EventStoreConstants.WORKFLOW_ID)) {
            queryBuilder = QueryBuilderUtil.addToQuery(queryBuilder, EventStoreConstants.WORKFLOW_ID,
                    queryParams.getFirst(EventStoreConstants.WORKFLOW_ID));
        }
        QueryBuilderUtil.addDateRange(queryBuilder, EventStoreConstants.START_TIMESTAMP, fromDateTime,
                toDateTime);
    }

    SearchSourceBuilder buildESRequestToGetWorkflowListFullTextSearch(GetWorkflowsTextSearchRequest getWorkflowsTextSearchRequest) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(getWorkflowsTextSearchRequest.getSize());
        searchSourceBuilder.from(getWorkflowsTextSearchRequest.getFrom());
        MultiMatchQueryBuilder queryBuilder = QueryBuilders.multiMatchQuery(getWorkflowsTextSearchRequest.getSearch(),
                "_all");
        searchSourceBuilder.query(queryBuilder);
        return searchSourceBuilder;
    }

    GetWorkflowsResult buildResponse(SearchResult result) {
        List<SearchResult.Hit<Map, Void>> hits = result.getHits(Map.class);
        List<Map> workflowMap = hits.stream().map(hit -> hit.source).collect(Collectors.toList());
        workflowMap.forEach(x -> x.keySet().remove("es_metadata_id"));
        return new GetWorkflowsResult(Optional.ofNullable(result.getTotal()).orElse(0), workflowMap);
    }
}
