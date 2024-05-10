package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.GetWorkflowsRequest;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.GetWorkflowsTextSearchRequest;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.common.xcontent.ToXContent;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MultiMatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Slf4j
public class GetWorkflowsResolver {
    private static final String FROM_DATE_TIME = "fromDateTime";
    private static final String TO_DATE_TIME = "toDateTime";
    private static final String FROM = "from";
    private static final String SIZE = "size";
    private static final List<String> STATIC_FIELDS = Arrays.asList(FROM_DATE_TIME, TO_DATE_TIME, FROM, SIZE);
    private static final String[] EXCLUDE_FIELDS = new String[]{"es_metadata_id", "dropOffQueue", "nextRetry"};
    private static final List<String> MULTI_VALUED_FIELDS = Arrays.asList("inttraReferenceNumber", "carrierReferenceNumber",
            "shipmentId", "shipperReferenceNumber", "forwardersReferenceNumber", "interchangeControlReferenceNumber");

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

        ToXContent.MapParams mapParams = new ToXContent.MapParams(Collections.singletonMap("pretty", "true"));
        log.debug(searchSourceBuilder.toString(mapParams));
        return searchSourceBuilder;
    }

    private void addDynamicQueryParams(MultivaluedMap<String, String> queryParams, BoolQueryBuilder queryBuilder) {
        for (String theKey : queryParams.keySet())
            if (!STATIC_FIELDS.contains(theKey)) {
                if (MULTI_VALUED_FIELDS.contains(theKey)) {
                    queryBuilder = QueryBuilderUtil.addMultiValueToQuery(
                            queryBuilder, theKey + EventStoreConstants.KEYWORD, queryParams.getFirst(theKey));
                } else {
                    queryBuilder = QueryBuilderUtil.addToQuery(
                    queryBuilder, theKey + EventStoreConstants.KEYWORD, queryParams.getFirst(theKey));
                }
            }
    }

    private void addStaticQueryParams(MultivaluedMap<String, String> queryParams, BoolQueryBuilder queryBuilder) {
        String fromDateTime = queryParams.getFirst(FROM_DATE_TIME);
        String toDateTime = queryParams.getFirst(TO_DATE_TIME);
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
        List<SearchResult.Hit<TreeMap, Void>> hits = result.getHits(TreeMap.class);
        List<Map> workflowMap = hits.stream().map(hit -> hit.source).collect(Collectors.toList());
        workflowMap.forEach(x -> x.keySet().remove("es_metadata_id"));
        
        return new GetWorkflowsResult(Optional.ofNullable(result.getTotal()).orElse(0l), workflowMap);
    }
}
