package com.inttra.mercury.txtracking.service.elasticsearch;

import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.MetaData;
import com.inttra.mercury.txtracking.networkServices.ContainerEventService;
import io.searchbox.core.MultiSearchResult;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import javax.inject.Inject;
import javax.ws.rs.core.MultivaluedMap;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class ContainerEventModuleSearch implements ModuleSearch {
    public enum QUERY_PARAMETERS {
        from,
        size,
        startTimestamp,
        endTimestamp,
        scacCode,
        inboundFilename,
        interchangeControlReferenceNumber,
        documentControlNumber,
        carrierBookingReference,
        billOfLadingReferences,
        statusEventCode,
        containerEventId,
        containerEventOutboundEdiId,
        containerEventOutboundCustomer
    }

    public enum ES_FIELDS {
        component("component"),
        workflowId("workflowId"),
        timestamp("timestamp"),
        status("status"),
        existStatus("eventContent.exitStatus"),
        startTimestamp("startTimestamp"),
        originalFileName("eventContent.projections.originalFileName"),
        interchangeControlReferenceNumber("eventContent.projections.interchangeControlReferenceNumber"),
        documentControlNumber("eventContent.projections.documentControlNumber"),
        mftId("eventContent.projections.mftId"),
        inftpfilepickuptime("eventContent.projections.inftpfilepickuptime"),
        xlogId("eventContent.projections.xlogId"),
        ediId("eventContent.projections.ediId"),
        integrationProfileId("eventContent.projections.integrationProfileId"),
        integrationProfileFormatId("eventContent.projections.integrationProfileFormatId"),
        containerEventId("tokens.containerEventId"),
        statusEventCode("tokens.statusEventCode"),
        statusEventDate("tokens.statusEventDate"),
        equipmentIdentifier("tokens.equipmentIdentifier"),
        statusEventLocation("tokens.statusEventLocation"),
        scac("tokens.scac"),
        billOfLadingReferences("tokens.billOfLadingReferences"),
        carrierBookingReference("tokens.carrierBookingReference"),
        containerEventOutboundEdiId("tokens.containerEventOutboundEdiId"),
        containerEventOutboundCustomer("tokens.containerEventOutboundCustomer"),
        subscriptionHashKey("tokens.subscriptionHashKey"),
        containerEventOutboundS3FileName("tokens.containerEventOutboundS3FileName"),
        containerEventOutboundCreateDate("tokens.containerEventOutboundCreateDate")
        ;

        private String field;
        ES_FIELDS(String field) {
            this.field = field;
        }

        public String getField() {
            return field;
        }
    }

    private static final int DEFAULT_SEARCH_DAYS = 7;
    private static final Map<String, String> MULTI_VALUE_SEARCH_PARAMETERS = Map.of(
            QUERY_PARAMETERS.inboundFilename.name(), ES_FIELDS.originalFileName.getField(),
            QUERY_PARAMETERS.interchangeControlReferenceNumber.name(), ES_FIELDS.interchangeControlReferenceNumber.getField(),
            QUERY_PARAMETERS.documentControlNumber.name(), ES_FIELDS.documentControlNumber.getField(),
            QUERY_PARAMETERS.scacCode.name(), ES_FIELDS.scac.getField(),
            QUERY_PARAMETERS.carrierBookingReference.name(), ES_FIELDS.carrierBookingReference.getField(),
            QUERY_PARAMETERS.billOfLadingReferences.name(), ES_FIELDS.billOfLadingReferences.getField(),
            QUERY_PARAMETERS.statusEventCode.name(), ES_FIELDS.statusEventCode.getField(),
            QUERY_PARAMETERS.containerEventId.name(), ES_FIELDS.containerEventId.getField()
            );

    private final ElasticSearchUtil elasticSearchUtil;
    private final ContainerEventService containerEventService;

    @Inject
    public ContainerEventModuleSearch(ElasticSearchUtil elasticSearchUtil,
                                      ContainerEventService containerEventService) {
        this.elasticSearchUtil = elasticSearchUtil;
        this.containerEventService = containerEventService;
    }

    @Override
    public GetWorkflowsResult getSearchResults(MultivaluedMap<String, String> queryParams) {
        // Find workFlowIds matching search parameters
        SearchSourceBuilder searchSourceBuilder = buildQuerySearchRequest(queryParams);
        SearchResult searchResult = elasticSearchUtil.executeSearch(searchSourceBuilder, ElasticSearchUtil.DEFAULT_ES_TRANSACTION_TRACKING_INDEX);

        // Get distinct set of workflowIds
        Set<String> inboundWorkflows = getWorkflowIds(searchResult);

        // Collect all workflow transactions per workflow id
        // One workflowId may have many ES transactions
        // ce-splitter -> ce-transformer -> visibility-inbound -> visibility-matcher -> visibility-outbound
        List<SearchSourceBuilder> searchSourceBuilderList = inboundWorkflows
                .stream()
                .map(this::buildWorkflowQuery)
                .collect(Collectors.toList());
        MultiSearchResult multiSearchResult = elasticSearchUtil.executeMultiSearch(searchSourceBuilderList, ElasticSearchUtil.DEFAULT_ES_TRANSACTION_TRACKING_INDEX );

        // Merge group of workflow transactions into one map
        return mapWorkflows(multiSearchResult);
    }

    /**
     * Build ES Query based on user inputs (search parameters)
     * @param queryParams Search parameters provided by user
     * @return SearchSourceBuilder
     */
    private SearchSourceBuilder buildQuerySearchRequest(MultivaluedMap<String, String> queryParams ) {
        // Limit search to visibility components
        BoolQueryBuilder componentQuery = createVisibilityComponentQuery("visibility-", "ce-");

        // Limit search by date range, default to last SEARCH_DAYS if not procided
        RangeQueryBuilder dateQuery = createStartDateRange(queryParams);
        final BoolQueryBuilder searchQuery = QueryBuilders.boolQuery()
                .must(componentQuery)
                .must(dateQuery);

        // Add queries for KNOWN attributes which can have multiple values
        MULTI_VALUE_SEARCH_PARAMETERS.entrySet()
                .stream()
                .map(entry -> {
                    return createMultiMatchPhraseQuery(entry.getKey(), queryParams, entry.getValue());
                })
                .filter(Objects::nonNull)
                .forEach(searchQuery::must);

        //TODO: Consider adding UNKNOWN attributes from queryParams (as single value queries)

        int from = ElasticSearchUtil.getIntegerFromQueryParameters(queryParams, QUERY_PARAMETERS.from.name(), ElasticSearchUtil.DEFAULT_FROM);
        int size = ElasticSearchUtil.getIntegerFromQueryParameters(queryParams, QUERY_PARAMETERS.size.name(), ElasticSearchUtil.DEFAULT_SIZE);

        // Create Search Builder
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.from(from);
        searchSourceBuilder.size(size);
        searchSourceBuilder.query(searchQuery);
        searchSourceBuilder.sort(ES_FIELDS.timestamp.getField(), SortOrder.ASC);

        log.debug("Search Builder = {}", searchSourceBuilder);
        return searchSourceBuilder;
    }

    private BoolQueryBuilder createVisibilityComponentQuery(String ... componentNames) {
        BoolQueryBuilder componentQuery = new BoolQueryBuilder();
        for (String componentName : componentNames) {
            componentQuery.should(QueryBuilders.matchPhraseQuery(ES_FIELDS.component.getField(), componentName));
        }
        return componentQuery;
    }

    private RangeQueryBuilder createStartDateRange(MultivaluedMap<String, String> queryParams) {
        String startTimestamp = ElasticSearchUtil.getTimestampFromQueryParameters(queryParams,  QUERY_PARAMETERS.startTimestamp.name(), LocalDateTime.now(Clock.systemUTC()).minusDays(DEFAULT_SEARCH_DAYS));
        String endTimestamp = ElasticSearchUtil.getTimestampFromQueryParameters(queryParams, QUERY_PARAMETERS.endTimestamp.name(), LocalDateTime.now(Clock.systemUTC()));
        return QueryBuilders
                .rangeQuery(ES_FIELDS.startTimestamp.getField())
                .gte(startTimestamp)
                .to(endTimestamp);
    }

    /**
     * Get unique set of workflowIds from given search result
     * @param searchResult - Elasticsearch query results based on user search parameters
     * @return Set<String> - Set of workflow Ids
     */
    private Set<String> getWorkflowIds(SearchResult searchResult) {
        List<Map<String, Object>> hits = elasticSearchUtil.getHitsFromSearchResult(searchResult);
        return hits.stream()
                .map(hit -> (Map<String, Object>) hit.get(ElasticSearchUtil.SOURCE))
                .filter(Objects::nonNull)
                .map(hit -> {
                    return hit.get(ES_FIELDS.workflowId.getField());
                })
                .filter(Objects::nonNull)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    /**
     * Build ES Query for the given workflowId
     * @param workflowId WorkflowId for a container event transaction
     * @return SearchSourceBuilder
     */
    private SearchSourceBuilder buildWorkflowQuery(String workflowId) {
        // Always add component and date ranger query
        BoolQueryBuilder workflowQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.matchPhraseQuery(ES_FIELDS.workflowId.getField(), workflowId));

        // Create Search Builder, defaulting FROM and SIZE
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.from(ElasticSearchUtil.DEFAULT_FROM);
        searchSourceBuilder.size(ElasticSearchUtil.DEFAULT_SIZE);
        searchSourceBuilder.query(workflowQuery);
        searchSourceBuilder.sort(ES_FIELDS.timestamp.getField(), SortOrder.ASC);
        return searchSourceBuilder;
    }

    private BoolQueryBuilder createMultiMatchPhraseQuery(String queryParameterField, MultivaluedMap<String, String> queryParams, String esAttributeName) {
        Set<String> values = ElasticSearchUtil.getNonNullValuesFromQueryParameters(queryParameterField, queryParams);
        if (values != null && !values.isEmpty()) {
            BoolQueryBuilder queryBuilder = new BoolQueryBuilder();
            values.forEach(value -> queryBuilder.should(QueryBuilders.matchPhraseQuery(esAttributeName, value)));
            return queryBuilder;
        } else {
            return null;
        }
    }

    private GetWorkflowsResult mapWorkflows(MultiSearchResult multiSearchResult) {
        GetWorkflowsResult workflowsResult = new GetWorkflowsResult();
        Map<String, List<Map<String, Object>>> resultsAsMap = elasticSearchUtil.getResultAsMap(multiSearchResult.getJsonString(), elasticSearchUtil.MULTI_SEARCH_RESULT_TYPE);
        if (resultsAsMap != null && !resultsAsMap.isEmpty()) {
            List<Map<String, Object>> responses = resultsAsMap.getOrDefault("responses", Collections.emptyList());
            List transactionFlow = responses.stream()
                    .map(this::mapResultToTransaction)
                    .collect(Collectors.toList());
            workflowsResult.setTotal(transactionFlow.size());
            workflowsResult.setWorkflows(transactionFlow);
        }
        return workflowsResult;
    }

    private Map<String, String> mapResultToTransaction(Map<String, Object> searchResult) {
        List<Map<String, Object>> hits = elasticSearchUtil.getHitsFromMap(searchResult);
        Map<String, String> transactionFlowDetails = new HashMap<>();
        hits.stream()
                .map(hit -> (Map<String, Object>) hit.get(ElasticSearchUtil.SOURCE))
                .filter(Objects::nonNull)
                .forEach(hit -> {
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.originalFileName);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.interchangeControlReferenceNumber);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.documentControlNumber);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.mftId);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.inftpfilepickuptime);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.xlogId);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.ediId);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.integrationProfileId);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.integrationProfileFormatId);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.containerEventId);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.statusEventCode);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.statusEventDate);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.equipmentIdentifier);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.statusEventLocation);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.scac);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.billOfLadingReferences);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.carrierBookingReference);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.containerEventOutboundCustomer);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.containerEventOutboundEdiId);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.subscriptionHashKey);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.containerEventOutboundS3FileName);
                    copyValue(hit, transactionFlowDetails, ES_FIELDS.containerEventOutboundCreateDate);

                    String component = hit.getOrDefault(ES_FIELDS.component.getField(), "").toString();
                    String failure = isFailure(hit).toString();
                    transactionFlowDetails.put(component, failure);

                });
        String containerEventId = transactionFlowDetails.get(ES_FIELDS.containerEventId.name());
        Map<String, Object> containerEvent = containerEventService.getContainerEventAsMap(containerEventId).orElse(Collections.emptyMap());
        Map<String, Object> enrichmentProperties = (Map<String, Object>)containerEvent.getOrDefault("enrichedProperties", Collections.emptyMap());
        List<String> matchedSi = (List<String>) enrichmentProperties.getOrDefault("matchedShippingInstructions", Collections.emptyList());
        List<String> matchedBl = (List<String>) enrichmentProperties.getOrDefault("matchedBillOfLadings", Collections.emptyList());
        List<Map<String, Object>> matchedBookings = (List<Map<String, Object>>) enrichmentProperties.getOrDefault("matchedBookings", Collections.emptyMap());
        List<String> matchedBk = matchedBookings
                .stream()
                .map(mapObj -> (String)mapObj.get("bookingNumber"))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        transactionFlowDetails.put("matchedSi", String.join(",", matchedSi));
        transactionFlowDetails.put("matchedBl", String.join(",", matchedBl));
        transactionFlowDetails.put("matchedBk", String.join(",", matchedBk));
        return transactionFlowDetails;
    }

    private void copyValue(Map<String, Object> source, Map<String, String> destination, ES_FIELDS key) {
        String value = null;
        if (key.getField().contains(".")) {
            String[] keys = key.getField().split("\\.");
            int lastIndex = keys.length - 1;
            Map<String, Object> src = source;
            for (int i = 0; i < lastIndex; i++) {
                src = (Map<String, Object>)src.getOrDefault(keys[i], Collections.emptyMap());
            }
            if (src != null && src.containsKey(keys[lastIndex])) {
                value = src.get(keys[lastIndex]).toString();
            }
        } else {
            if (source != null && source.containsKey(key.getField())) {
                value = source.get(key.getField()).toString();
            }
        }
        if (value != null) {
            destination.put(key.name(), value);
        }
    }

    private Boolean isFailure(Map<String, Object> source) {
        String status = (String)source.getOrDefault(ES_FIELDS.status.getField(), MetaData.EXIT_STATUS_SUCCESS);
        String exitStatus = (String)source.getOrDefault(ES_FIELDS.existStatus.getField(), MetaData.EXIT_STATUS_SUCCESS);
        return (MetaData.EXIT_STATUS_FAILURE.equalsIgnoreCase(status) || MetaData.EXIT_STATUS_FAILURE.equalsIgnoreCase(exitStatus));
    }

}
