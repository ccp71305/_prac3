package com.inttra.mercury.txtracking.service.elasticsearch;

import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.networkServices.ContainerEventService;
import io.searchbox.core.MultiSearchResult;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import javax.inject.Inject;
import javax.ws.rs.core.MultivaluedMap;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class ContainerEventModuleSearch implements ModuleSearch {
    public static final int DEFAULT_FROM = 0;
    public static final int DEFAULT_SIZE = 100;

    // Search parameters not found in ES INDEX
    public enum QUERY_PARAMETERS {
        from,
        size,
        startTimestamp,
        endTimestamp;
        private final static HashSet<String> names = new HashSet<>();
        static {
            for (QUERY_PARAMETERS parameter : QUERY_PARAMETERS.values()) {
                names.add(parameter.name());
            }
        }
        public static boolean contains(String fieldName) {
            return names.contains(fieldName);
        }
    }

    // Searchable ES INDEX fields
    public enum ES_FIELDS {
        component("component", false),
        workflowId("workflowId", true),
        rootWorkflowId("rootWorkflowId", true),
        timestamp("timestamp", false),
        status("status", false),
        existStatus("eventContent.exitStatus", false),
        startTimestamp("startTimestamp", true),
        originalFileName("eventContent.projections.originalFileName", true),
        interchangeControlReferenceNumber("eventContent.projections.interchangeControlReferenceNumber", true),
        documentControlNumber("eventContent.projections.documentControlNumber", true),
        mftId("eventContent.projections.mftId", true),
        inftpfilepickuptime("eventContent.projections.inftpfilepickuptime", true),
        xlogId("eventContent.projections.xlogId", true),
        ediId("eventContent.projections.ediId", true),
        integrationProfileId("eventContent.projections.integrationProfileId", true),
        integrationProfileFormatId("eventContent.projections.integrationProfileFormatId", true),
        containerEventId("tokens.containerEventId", true),
        statusEventCode("tokens.statusEventCode", true),
        statusEventDate("tokens.statusEventDate", true),
        equipmentIdentifier("tokens.equipmentIdentifier", true),
        statusEventLocation("tokens.statusEventLocation", true),
        scac("tokens.scac", true),
        billOfLadingReferences("tokens.billOfLadingReferences", true),
        carrierBookingReference("tokens.carrierBookingReference", true),
        containerEventOutboundEdiId("tokens.containerEventOutboundEdiId", true),
        containerEventOutboundCustomer("tokens.containerEventOutboundCustomer", true),
        subscriptionHashKey("tokens.subscriptionHashKey", true),
        containerEventOutboundS3FileName("tokens.containerEventOutboundS3FileName", true),
        containerEventOutboundCreateDate("tokens.containerEventOutboundCreateDate", true),
        containerEventOutboundS3Bucket("tokens.containerEventOutboundS3Bucket", true),
        containerEventOutboundIPFId("tokens.containerEventOutboundIPFId", true),
        annotations("annotations", false),
        ;
        private final static HashSet<String> names = new HashSet<>();
        static {
            for (ES_FIELDS esField : ES_FIELDS.values()) {
                names.add(esField.name());
            }
        }
        public static boolean contains(String fieldName) {
            return names.contains(fieldName);
        }
        private String field;
        private boolean includeInOutbound;
        ES_FIELDS(String field, boolean includeInOutbound) {
            this.field = field;
            this.includeInOutbound = includeInOutbound;
        }

        public String getField() {
            return field;
        }
        public boolean isIncludeInOutbound() {
            return includeInOutbound;
        }
    }

    // ES FIELDS that may have more than one search value
    private static final Set<ES_FIELDS> MULTI_VALUE_SEARCH_PARAMETERS = Set.of(
            ES_FIELDS.equipmentIdentifier,
            ES_FIELDS.carrierBookingReference,
            ES_FIELDS.billOfLadingReferences,
            ES_FIELDS.containerEventOutboundEdiId,
            ES_FIELDS.containerEventOutboundCustomer,
            ES_FIELDS.interchangeControlReferenceNumber,
            ES_FIELDS.documentControlNumber);

    public enum CONTAINER_EVENT_FIELDS {
        matchedSI,
        matchedBK,
        matchedBL,
        recipients,
    }

    private static final int DEFAULT_SEARCH_DAYS = 7;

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
        SearchResult searchResult = elasticSearchUtil.executeSearch(searchSourceBuilder);

        // Get distinct set of workflowIds
        Map<String, Map<String, String>> workflowMap = new LinkedHashMap<>();
        getContainerEventWorkflowsFromSearchResults(searchResult, workflowMap);
        log.debug("Searchable Workflow Ids: {}", workflowMap.keySet());
        if (workflowMap.isEmpty()) {
            return new GetWorkflowsResult();
        }

        // Collect all workflow transactions per workflow id
        // One workflowId may have many ES transactions
        // ce-splitter -> ce-transformer -> visibility-inbound -> visibility-matcher -> visibility-outbound
        List<SearchSourceBuilder> searchSourceBuilderList = workflowMap.keySet()
                .stream()
                .map(this::buildWorkflowQuery)
                .collect(Collectors.toList());
        MultiSearchResult multiSearchResult = elasticSearchUtil.executeMultiSearch(searchSourceBuilderList);

        // Merge group of workflow transactions into one map
        return updateWorkflows(workflowMap, multiSearchResult);
    }

    /**
     * Build ES Query based on user inputs (search parameters)
     * @param queryParams Search parameters provided by user
     * @return SearchSourceBuilder
     */
    private SearchSourceBuilder buildQuerySearchRequest(MultivaluedMap<String, String> queryParams ) {
        // Limit search to visibility components
        BoolQueryBuilder componentQuery = createVisibilityComponentQuery("visibility-", "ce-");

        // Limit search by date range, default to last SEARCH_DAYS if not provided
        RangeQueryBuilder dateQuery = createStartDateRange(queryParams);
        final BoolQueryBuilder searchQuery = QueryBuilders.boolQuery()
                .must(componentQuery)
                .must(dateQuery);

        // Add multi-valued search parameters
        MULTI_VALUE_SEARCH_PARAMETERS.stream()
                .map(multiParameter -> {
                    return createMultiMatchPhraseQuery(multiParameter.name(), queryParams, multiParameter.getField());
                })
                .filter(Objects::nonNull)
                .forEach(searchQuery::must);

        // Add single valued search parameters
        // If requested search parameter is known
        // and Not in found in QUERY_PARAMETERS enum
        // and Not in found in MULTI_VALUE_SEARCH_PARAMETERS set
        // and has a valid value
        // then add a MUST search query
        queryParams.forEach((searchParameter, values) -> {
            if (ES_FIELDS.contains(searchParameter) &&
                    !QUERY_PARAMETERS.contains(searchParameter) &&
                    !MULTI_VALUE_SEARCH_PARAMETERS.contains(ES_FIELDS.valueOf(searchParameter)) &&
                    values != null &&
                    values.size() > 0 &&
                    values.get(0) != null &&
                    Strings.isNotBlank(values.get(0))) {
                ES_FIELDS searchField = ES_FIELDS.valueOf(searchParameter);
                searchQuery.must(QueryBuilders.matchPhraseQuery(searchField.getField(), values.get(0)));
            }
        });
        int from = ParameterUtil.getIntegerFromQueryParameters(queryParams, QUERY_PARAMETERS.from.name(), DEFAULT_FROM);
        int size = ParameterUtil.getIntegerFromQueryParameters(queryParams, QUERY_PARAMETERS.size.name(), DEFAULT_SIZE);

        // Create Search Builder
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.from(from);
        searchSourceBuilder.size(size);
        searchSourceBuilder.query(searchQuery);
        searchSourceBuilder.sort(ES_FIELDS.timestamp.getField(), SortOrder.ASC);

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
        String startTimestamp = ParameterUtil.getTimestampFromQueryParameters(queryParams,
                QUERY_PARAMETERS.startTimestamp.name(),
                ElasticSearchUtil.ES_TIMESTAMP_FORMATTER,
                LocalDateTime.now(Clock.systemUTC()).minusDays(DEFAULT_SEARCH_DAYS));
        String endTimestamp = ParameterUtil.getTimestampFromQueryParameters(queryParams,
                QUERY_PARAMETERS.endTimestamp.name(),
                ElasticSearchUtil.ES_TIMESTAMP_FORMATTER,
                LocalDateTime.now(Clock.systemUTC()));
        return QueryBuilders
                .rangeQuery(ES_FIELDS.startTimestamp.getField())
                .gte(startTimestamp)
                .to(endTimestamp);
    }

    /**
     * Build transaction workflow from Elasticsearch Results
     * @param searchResult - Elasticsearch query results based on user search parameters
     */
    private void getContainerEventWorkflowsFromSearchResults(SearchResult searchResult,
                                                             Map<String, Map<String, String>> workflowMap) {
        List<Map<String, Object>> hits = elasticSearchUtil.getHitsFromSearchResult(searchResult);
        mapSearchResultHitsTpContainerEventWorkflows(hits, workflowMap);
    }

    /**
     * Build transaction workflow from Elasticsearch Results (as amp)
     * @param searchResult - Elasticsearch query results based on user search parameters
     */
    private void getContainerEventWorkflowsFromSearchResults(Map<String, Object> searchResult,
                                                             Map<String, Map<String, String>> workflowMap) {
        List<Map<String, Object>> hits = elasticSearchUtil.getHitsFromMap(searchResult);
        mapSearchResultHitsTpContainerEventWorkflows(hits, workflowMap);
    }

    /**
     * Build transaction workflow from Elasticsearch Results (as amp)
     * @param hits - Hits from Elasticsearch query results based on user search parameters
     */
    private void mapSearchResultHitsTpContainerEventWorkflows(List<Map<String, Object>> hits,
                                                             Map<String, Map<String, String>> workflowMap) {
        hits
                .stream()
                .filter(Objects::nonNull)
                .map(hit -> (Map<String, Object>) hit.get(ElasticSearchUtil.SOURCE))
                .filter(Objects::nonNull)
                .forEach(source -> {
                    String workflowId = (String) source.get(ES_FIELDS.workflowId.getField());
                    if (Strings.isNotBlank(workflowId)) {
                        addWorkflowFields(source, workflowId, workflowMap);
                        addComponentStatus(source, workflowId, workflowMap);
                    }
                });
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
        searchSourceBuilder.from(DEFAULT_FROM);
        searchSourceBuilder.size(DEFAULT_SIZE);
        searchSourceBuilder.query(workflowQuery);
        searchSourceBuilder.sort(ES_FIELDS.timestamp.getField(), SortOrder.ASC);
        return searchSourceBuilder;
    }

    private BoolQueryBuilder createMultiMatchPhraseQuery(String queryParameterField, MultivaluedMap<String, String> queryParams, String esAttributeName) {
        Set<String> values = ParameterUtil.getNonNullValuesFromQueryParameters(queryParameterField, queryParams);
        if (values != null && !values.isEmpty()) {
            BoolQueryBuilder queryBuilder = new BoolQueryBuilder();
            values.forEach(value -> queryBuilder.should(QueryBuilders.matchPhraseQuery(esAttributeName, value)));
            return queryBuilder;
        } else {
            return null;
        }
    }

    private GetWorkflowsResult updateWorkflows(Map<String, Map<String, String>> workflowMap, MultiSearchResult multiSearchResult) {
        GetWorkflowsResult workflowsResult = new GetWorkflowsResult();
        Map<String, List<Map<String, Object>>> resultsAsMap = elasticSearchUtil.getResultAsMap(multiSearchResult.getJsonString(), elasticSearchUtil.MULTI_SEARCH_RESULT_TYPE);
        if (resultsAsMap != null && !resultsAsMap.isEmpty()) {
            // list of response per workflowId query
            List<Map<String, Object>> responses = resultsAsMap.getOrDefault("responses", Collections.emptyList());
            responses.stream()
                    .filter(Objects::nonNull)
                    .forEach(searchResultAsMap -> {
                        getContainerEventWorkflowsFromSearchResults(searchResultAsMap, workflowMap);
                    });
            workflowMap.values().forEach(this::mapContainerEventDetailsToTransaction);
            workflowsResult.setTotal(workflowMap.size());
            workflowsResult.setWorkflows(new ArrayList(workflowMap.values()));
        }
        return workflowsResult;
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

    private void mapContainerEventDetailsToTransaction(Map<String, String> transactionFlowDetails) {
        String containerEventId = transactionFlowDetails.get(ES_FIELDS.containerEventId.name());
        Map<String, Object> containerEvent = containerEventService.getContainerEventAsMap(containerEventId).orElse(Collections.emptyMap());
        if (!containerEvent.isEmpty()) {
            Map<String, Object> enrichmentProperties = (Map<String, Object>) containerEvent.getOrDefault("enrichedProperties", Collections.emptyMap());

            List<String> matchedSi = getValueFromMapOfObjects(enrichmentProperties, "matchedShippingInstructions", Collections.emptyList());
            concatListAndPutIntoTransaction(transactionFlowDetails, CONTAINER_EVENT_FIELDS.matchedSI.name(), matchedSi);

            List<String> matchedBl = getValueFromMapOfObjects(enrichmentProperties, "matchedBillOfLadings", Collections.emptyList());
            concatListAndPutIntoTransaction(transactionFlowDetails, CONTAINER_EVENT_FIELDS.matchedBL.name(), matchedBl);

            List<Map<String, Object>> matchedBookings = getValueFromMapOfObjects(enrichmentProperties, "matchedBookings", Collections.emptyList());
            List<String> matchedBk = matchedBookings
                    .stream()
                    .map(mapObj -> (String) mapObj.get("bookingNumber"))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            concatListAndPutIntoTransaction(transactionFlowDetails, CONTAINER_EVENT_FIELDS.matchedBK.name(), matchedBk);

            List<Map<String, Object>> requestedRecipients = getValueFromMapOfObjects(enrichmentProperties, "requestedRecipients", Collections.emptyList());
            List<String> requestedRecipientIds = requestedRecipients
                    .stream()
                    .map(mapObj -> (String) mapObj.get("inttraCompanyId"))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            concatListAndPutIntoTransaction(transactionFlowDetails, CONTAINER_EVENT_FIELDS.recipients.name(), requestedRecipientIds);
        }
    }

    private <T> T getValueFromMapOfObjects(Map<String, Object> mapOfObjects, String key, T defaultValue ) {
        T value = (T) mapOfObjects.get(key);
        return (value == null) ? defaultValue : value;
    }

    private void concatListAndPutIntoTransaction(Map<String, String> transactionFlowDetails, String key, List<String> list ) {
        if (list != null) {
            transactionFlowDetails.put(key, String.join(",", list));
        }
    }

    private void addWorkflowFields(Map<String, Object> source, String workflowId, Map<String, Map<String, String>> workflowMap) {
        Map<String, String> containerEventResponse = workflowMap.getOrDefault(workflowId, new LinkedHashMap<>());
        Arrays.stream(ES_FIELDS.values())
                .filter(ES_FIELDS::isIncludeInOutbound)
                .forEach(esField -> {
                    copyValue(source, containerEventResponse, esField);
                });
        workflowMap.put(workflowId, containerEventResponse);
    }

    private void addComponentStatus(Map<String, Object> source, String workflowId, Map<String, Map<String, String>> workflowMap) {
        Map<String, String> containerEventResponse = workflowMap.getOrDefault(workflowId, new LinkedHashMap<>());
        String component = (String) source.get(ES_FIELDS.component.getField());
        if (source.containsKey(ES_FIELDS.annotations.getField())) {
            Map<String, Object> annotations = (Map<String, Object>)source.get(ES_FIELDS.annotations.getField());
            List<Map<String, String>> annotationList = (List<Map<String, String>>) annotations.get("Annotations");
            String errors = annotationList
                    .stream()
                    .map(annotation -> {
                        return annotation.get("code") + " -> " + annotation.get("value");
                    })
                    .collect(Collectors.joining("\n"));
            containerEventResponse.put(component, errors);
        } else {
            String status = (String) source.get(ES_FIELDS.status.getField());
            containerEventResponse.put(component, status);
        }
        workflowMap.put(workflowId, containerEventResponse);
    }
}
