package com.inttra.mercury.txtracking.service.elasticsearch;

import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.networkServices.ContainerEventService;
import io.searchbox.core.MultiSearchResult;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import javax.inject.Inject;
import javax.ws.rs.core.MultivaluedMap;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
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
    public static final String OUTBOUND_COMPONENT_KEY = "visibility-outbound";
    public static final int DEFAULT_FROM = 0;
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 1000;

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
        component("component", false, false, false),
        workflowId("workflowId", true, false, false),
        rootWorkflowId("rootWorkflowId", true, false, false),
        timestamp("timestamp", false, false, false),
        status("status", false, false, false),
        existStatus("eventContent.exitStatus", false, false, false),
        startTimestamp("startTimestamp", true, false, false),
        originalFileName("eventContent.projections.originalFileName", true, false, false),
        interchangeControlReferenceNumber("eventContent.projections.interchangeControlReferenceNumber", true, false, true),
        documentControlNumber("eventContent.projections.documentControlNumber", true, false, true),
        mftId("eventContent.projections.mftId", true, false, false),
        inftpfilepickuptime("eventContent.projections.inftpfilepickuptime", true, false, false),
        xlogId("eventContent.projections.xlogId", true, false, false),
        ediId("eventContent.projections.ediId", true, false, false),
        integrationProfileId("eventContent.projections.integrationProfileId", true, false, false),
        integrationProfileFormatId("eventContent.projections.integrationProfileFormatId", true, false, false),
        containerEventId("tokens.containerEventId", true, false, false),
        statusEventCode("tokens.statusEventCode", true, false, false),
        statusEventDate("tokens.statusEventDate", true, false, false),
        equipmentIdentifier("tokens.equipmentIdentifier", true, false, true),
        statusEventLocation("tokens.statusEventLocation", true, false, false),
        scac("tokens.scac", true, false, false),
        billOfLadingReferences("tokens.billOfLadingReferences", true, false, true),
        carrierBookingReference("tokens.carrierBookingReference", true, false, true),
        containerEventOutboundEdiId("tokens.containerEventOutboundEdiId", true, true, true),
        containerEventOutboundCustomer("tokens.containerEventOutboundCustomer", true, true, true),
        subscriptionHashKey("tokens.subscriptionHashKey", true, true, false),
        containerEventOutboundS3FileName("tokens.containerEventOutboundS3FileName", true, true, false),
        containerEventOutboundCreateDate("tokens.containerEventOutboundCreateDate", true, true, false),
        containerEventOutboundS3Bucket("tokens.containerEventOutboundS3Bucket", true, true, false),
        containerEventOutboundIPFId("tokens.containerEventOutboundIPFId", true, true, false),
        annotations("annotations", false, false, false),
        messageId("eventContent.messageId", false, false, false),
        foundMatchingTransactions("tokens.foundMatchingTransactions", true, false, false),
        inboundS3FileName("eventContent.projections.inboundS3FileName", false, false, false),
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
        private final String field;
        private final boolean includeInResponse;
        private final boolean outboundWorkflow;
        private final boolean allowMultiSearch;
        ES_FIELDS(String field,
                  boolean includeInResponse,
                  boolean outboundWorkflow,
                  boolean allowMultiSearch) {
            this.field = field;
            this.includeInResponse = includeInResponse;
            this.outboundWorkflow = outboundWorkflow;
            this.allowMultiSearch = allowMultiSearch;
        }

        public String getField() {
            return field;
        }
        public boolean isIncludeInResponse() {
            return includeInResponse;
        }
        public boolean isOutboundWorkflow() {
            return outboundWorkflow;
        }
        public boolean isMultiSearch() {
            return allowMultiSearch;
        }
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
        log.debug("Build query complete");
        SearchResult searchResult = elasticSearchUtil.executeSearch(searchSourceBuilder);
        log.debug("Search complete");

        // Get distinct set of workflowIds
        Map<String, Map<String, Object>> workflowMap = getContainerEventWorkflowsFromSearchResults(searchResult);
        log.debug("Mapping complete - count: {}", workflowMap.size());
        if (workflowMap.isEmpty()) {
            return new GetWorkflowsResult(0, Collections.emptyList());
        }

        // Total workflows based on search request
        int totalWorkflowCount = workflowMap.keySet().size();

        // Pagination details (limit workflow list to desired page details)
        int from = Math.max(0, ParameterUtil.getIntegerFromQueryParameters(queryParams, QUERY_PARAMETERS.from.name(), DEFAULT_FROM));
        int size = Math.max(0, ParameterUtil.getIntegerFromQueryParameters(queryParams, QUERY_PARAMETERS.size.name(), DEFAULT_SIZE));
        Map<String, Map<String, Object>> pagedWorkflow = workflowMap.entrySet()
                .stream()
                .skip(from)
                .limit(size)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (x, y) -> y, LinkedHashMap::new));

        log.debug("Paged workflow count: {}", pagedWorkflow.size());
        if (pagedWorkflow.isEmpty()) {
            return new GetWorkflowsResult(totalWorkflowCount, Collections.emptyList());
        }

        // Collect all workflow transactions per workflow id
        // One workflowId may have many ES transactions
        // ce-splitter -> ce-transformer -> visibility-inbound -> visibility-matcher -> visibility-outbound
        List<SearchSourceBuilder> searchSourceBuilderList = pagedWorkflow.keySet()
                .stream()
                .map(this::buildWorkflowQuery)
                .collect(Collectors.toList());
        log.debug("Multi search build complete - count: {}", searchSourceBuilderList.size());
        MultiSearchResult multiSearchResult = elasticSearchUtil.executeMultiSearch(searchSourceBuilderList);
        log.debug("Multi search result complete - count: {}", multiSearchResult.getResponses().size());

        // Merge group of workflow transactions into one map
        GetWorkflowsResult workflowsResult = updateWorkflows(pagedWorkflow, multiSearchResult);
        log.debug("Result mapping complete -> count: {}", workflowsResult.getWorkflows().size());
        workflowsResult.setTotal(totalWorkflowCount);
        return workflowsResult;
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

        // Add single valued search parameters
        // If requested search parameter is known
        // and Not in found in QUERY_PARAMETERS enum
        // and Not in found in MULTI_VALUE_SEARCH_PARAMETERS set
        // and has a valid value
        // then add a MUST search query
        queryParams.forEach((searchParameter, values) -> {
            if (ES_FIELDS.contains(searchParameter) &&
                    !QUERY_PARAMETERS.contains(searchParameter) &&
                    values != null &&
                    values.size() > 0) {
                ES_FIELDS searchField = ES_FIELDS.valueOf(searchParameter);
                QueryBuilder parameterQuery;
                if (searchField.isMultiSearch()) {
                    parameterQuery = createMultiMatchPhraseQuery(searchField.name(), queryParams, searchField.getField());
                } else {
                    parameterQuery = QueryBuilders.matchPhraseQuery(searchField.getField(), values.get(0));
                }
                if (parameterQuery != null) {
                    searchQuery.must(parameterQuery);
                }
            }
        });

        // Create Search Builder - always collect the maximum number of logs in the initial request
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.from(0);
        searchSourceBuilder.size(10000);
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
    private Map<String, Map<String, Object>> getContainerEventWorkflowsFromSearchResults(SearchResult searchResult) {
        Map<String, Map<String, Object>> workflowMap = new LinkedHashMap<>();
        List<Map<String, Object>> hits = elasticSearchUtil.getHitsFromSearchResult(searchResult);
        mapSearchResultHitsTpContainerEventWorkflows(hits, workflowMap);
        return workflowMap;
    }

    /**
     * Build transaction workflow from Elasticsearch Results (as amp)
     * @param hits - Hits from Elasticsearch query results based on user search parameters
     */
    @SuppressWarnings("unchecked")
    private void mapSearchResultHitsTpContainerEventWorkflows(List<Map<String, Object>> hits,
                                                             Map<String, Map<String, Object>> workflowMap) {
        hits
                .stream()
                .filter(Objects::nonNull)
                .map(hit -> (Map<String, Object>) hit.get(ElasticSearchUtil.SOURCE))
                .filter(Objects::nonNull)
                .forEach(source -> {
                    String workflowId = getValueFromElasticsearchSource(source, ES_FIELDS.workflowId);
                    if (Strings.isNotBlank(workflowId)) {
                        Map<String, Object> containerEventResponse = workflowMap.getOrDefault(workflowId, new LinkedHashMap<>());

                        // Add "non-outbound" transaction details
                        Arrays.stream(ES_FIELDS.values())
                                .filter(esField -> esField.isIncludeInResponse() && !esField.isOutboundWorkflow())
                                .forEach(esField -> {
                                    String value = getValueFromElasticsearchSource(source, esField);
                                    if (Strings.isNotBlank(value)) {
                                        containerEventResponse.putIfAbsent(esField.name(), value);
                                    }
                                });

                        String component = getValueFromElasticsearchSource(source, ES_FIELDS.component);
                        String messageId = getValueFromElasticsearchSource(source, ES_FIELDS.messageId);
                        String status = getComponentStatus(source);

                        // add outbound details as a separate map
                        if (component.equalsIgnoreCase(OUTBOUND_COMPONENT_KEY) && Strings.isNotBlank(messageId) ) {
                            Map<String, Map<String, String>> outboundTransactionMap = (Map<String, Map<String, String>>)containerEventResponse.getOrDefault(component, new LinkedHashMap<>());
                            Map<String, String> outboundTransaction = outboundTransactionMap.getOrDefault(messageId, new LinkedHashMap<>());
                            Arrays.stream(ES_FIELDS.values())
                                    .filter(esField -> esField.isIncludeInResponse() && esField.isOutboundWorkflow())
                                    .forEach(esField -> outboundTransaction.put(esField.name(), getValueFromElasticsearchSource(source, esField)));
                            outboundTransaction.put(ES_FIELDS.status.name(), status);
                            outboundTransactionMap.put(messageId, outboundTransaction);
                            containerEventResponse.put(component, outboundTransactionMap);
                        } else {
                            containerEventResponse.put(component, status);
                        }
                        workflowMap.put(workflowId, containerEventResponse);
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
        searchSourceBuilder.from(0);
        searchSourceBuilder.size(10000);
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

    private GetWorkflowsResult updateWorkflows(Map<String, Map<String, Object>> workflowMap, MultiSearchResult multiSearchResult) {
        GetWorkflowsResult workflowsResult = new GetWorkflowsResult();
        Map<String, List<Map<String, Object>>> resultsAsMap = elasticSearchUtil.getResultAsMap(multiSearchResult.getJsonString(), ElasticSearchUtil.MULTI_SEARCH_RESULT_TYPE);
        if (resultsAsMap != null && !resultsAsMap.isEmpty()) {
            // list of response per workflowId query
            List<Map<String, Object>> responses = resultsAsMap.getOrDefault("responses", Collections.emptyList());
            LocalDateTime s1 = LocalDateTime.now(Clock.systemUTC());
            responses.parallelStream()
                    .filter(Objects::nonNull)
                    .forEach(searchResultAsMap -> {
                        LocalDateTime s = LocalDateTime.now(Clock.systemUTC());
                        List<Map<String, Object>> hits = elasticSearchUtil.getHitsFromMap(searchResultAsMap);
                        mapSearchResultHitsTpContainerEventWorkflows(hits, workflowMap);
                        log.debug("Time to build workflow map = {} ms", Duration.between(s, LocalDateTime.now(Clock.systemUTC())).toMillis());
                    });
            log.debug("Time to build ALL workflow map = {} ms", Duration.between(s1, LocalDateTime.now(Clock.systemUTC())).toMillis());
            s1 = LocalDateTime.now(Clock.systemUTC());
            workflowMap.values().parallelStream().forEach(transactionDetails -> {
                LocalDateTime s = LocalDateTime.now(Clock.systemUTC());
                mapContainerEventDetailsToTransaction(transactionDetails);
                log.debug("Time to update ce details = {} ms", Duration.between(s, LocalDateTime.now(Clock.systemUTC())).toMillis());
                s = LocalDateTime.now(Clock.systemUTC());
                transformOutboundTransactionsMapToList(transactionDetails);
                log.debug("Time to update outbound details = {} ms", Duration.between(s, LocalDateTime.now(Clock.systemUTC())).toMillis());
            });
            log.debug("Time to build update ALL details = {} ms", Duration.between(s1, LocalDateTime.now(Clock.systemUTC())).toMillis());
            workflowsResult.setWorkflows(new ArrayList(workflowMap.values()));
        }
        return workflowsResult;
    }

    @SuppressWarnings("unchecked")
    private String getValueFromElasticsearchSource(Map<String, Object> source, ES_FIELDS key) {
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
        return value;
    }

    @SuppressWarnings("unchecked")
    private void mapContainerEventDetailsToTransaction(Map<String, Object> transactionFlowDetails) {
        String containerEventId = (String)transactionFlowDetails.get(ES_FIELDS.containerEventId.name());
        LocalDateTime s1 = LocalDateTime.now(Clock.systemUTC());
        Map<String, Object> containerEvent = containerEventService.getContainerEventAsMap(containerEventId).orElse(Collections.emptyMap());
        log.debug("Time to get container event details for {} = {} ms", containerEventId, Duration.between(s1, LocalDateTime.now(Clock.systemUTC())).toMillis());
        s1 = LocalDateTime.now(Clock.systemUTC());
        if (!containerEvent.isEmpty()) {
            Map<String, Object> enrichmentProperties = (Map<String, Object>) containerEvent.getOrDefault("enrichedProperties", Collections.emptyMap());
            LocalDateTime s = LocalDateTime.now(Clock.systemUTC());
            mapListToTransactionWorkflow(enrichmentProperties, "matchedShippingInstructions", transactionFlowDetails, "matchedSI");
            log.debug("Time to update matchedShippingInstructions = {} ms", Duration.between(s, LocalDateTime.now(Clock.systemUTC())).toMillis());
            s = LocalDateTime.now(Clock.systemUTC());
            mapListToTransactionWorkflow(enrichmentProperties, "matchedBillOfLadings", transactionFlowDetails, "matchedBL");
            log.debug("Time to update matchedBillOfLadings = {} ms", Duration.between(s, LocalDateTime.now(Clock.systemUTC())).toMillis());
            s = LocalDateTime.now(Clock.systemUTC());
            mapListToTransactionWorkflow(enrichmentProperties, "matchedBookings", transactionFlowDetails, "matchedBK");
            log.debug("Time to update matchedBookings = {} ms", Duration.between(s, LocalDateTime.now(Clock.systemUTC())).toMillis());
            s = LocalDateTime.now(Clock.systemUTC());
            mapListToTransactionWorkflow(enrichmentProperties, "requestedRecipients", transactionFlowDetails, "recipients");
            log.debug("Time to update requestedRecipients = {} ms", Duration.between(s, LocalDateTime.now(Clock.systemUTC())).toMillis());
        }
        log.debug("Time to update ALL MATCHED details = {} ms", Duration.between(s1, LocalDateTime.now(Clock.systemUTC())).toMillis());
    }

    @SuppressWarnings("unchecked")
    private void mapListToTransactionWorkflow(Map<String, Object> source, String sourceKey,
                                              Map<String, Object> destination, String destinationKey) {
        List<String> valuesToBeConcatenated;
        if (sourceKey.equalsIgnoreCase("matchedBookings")) {
            List<Map<String, Object>> matchedProduct = Objects.requireNonNullElse((List<Map<String, Object>>) source.get(sourceKey), Collections.emptyList());
            valuesToBeConcatenated = matchedProduct
                    .stream()
                    .map(mapObj -> (String) mapObj.get("bookingNumber"))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } else if (sourceKey.equalsIgnoreCase("requestedRecipients")) {
            List<Map<String, Object>> requestedRecipients = Objects.requireNonNullElse((List<Map<String, Object>>) source.get(sourceKey), Collections.emptyList());
            valuesToBeConcatenated = requestedRecipients
                    .stream()
                    .map(mapObj -> (String) mapObj.get("inttraCompanyId"))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } else {
            valuesToBeConcatenated = Objects.requireNonNullElse((List<String>) source.get(sourceKey), Collections.emptyList());
        }
        destination.put(destinationKey, String.join(",", valuesToBeConcatenated));
    }

    @SuppressWarnings("unchecked")
    private String getComponentStatus(Map<String, Object> source) {
        if (source.containsKey(ES_FIELDS.annotations.getField())) {
            Map<String, Object> annotations = (Map<String, Object>)source.get(ES_FIELDS.annotations.getField());
            List<Map<String, String>> annotationList = (List<Map<String, String>>) annotations.get("Annotations");
            return annotationList
                    .stream()
                    .map(annotation -> annotation.get("code") + " -> " + annotation.get("value"))
                    .collect(Collectors.joining("\n"));
        } else {
            return (String) source.get(ES_FIELDS.status.getField());
        }
    }

    @SuppressWarnings("unchecked")
    private void transformOutboundTransactionsMapToList(Map<String, Object> transactionFlowDetails) {
        Map<String, Map<String, String>> outboundTransactionMap = (Map<String, Map<String, String>>)transactionFlowDetails.get(OUTBOUND_COMPONENT_KEY);
        if (outboundTransactionMap != null) {
            Collection<Map<String, String>> outboundTransactions = outboundTransactionMap.values();
            if (outboundTransactions.size() > 0) {
                transactionFlowDetails.put(OUTBOUND_COMPONENT_KEY, outboundTransactions);
            }
        }
    }
}
