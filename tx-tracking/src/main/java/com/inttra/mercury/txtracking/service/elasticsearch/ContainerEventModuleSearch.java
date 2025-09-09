package com.inttra.mercury.txtracking.service.elasticsearch;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.txtracking.config.TxTrackingConfig;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.networkServices.ContainerEventService;
import com.inttra.mercury.txtracking.service.S3SignatureService;
import io.searchbox.core.MultiSearchResult;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.MultivaluedMap;

import java.time.Clock;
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
import java.util.stream.Collectors;

@Slf4j
public class ContainerEventModuleSearch implements ModuleSearch {
    private final TxTrackingConfig config;
    public static final String WORKSPACE_FILE_URL = "workspaceFileURL";
    public static final String VISIBILITY_INBOUND_API = "visibility-inbound-api";
    public static final String VISIBILITY_INBOUND_CONSUMER = "visibility-inbound-consumer";
    private final S3SignatureService s3SignatureService;
    public static final String OUTBOUND_COMPONENT_KEY = "visibility-outbound";
    public static final String INBOUND_COMPONENT_KEY = "visibility-inbound";
    public static final String TRANSFORMER_COMPONENT_KEY = "ce-transformer";
    public static final String DISTRIBUTOR_COMPONENT_KEY = "distributor";
    public static final int DEFAULT_FROM = 0;
    public static final int DEFAULT_SIZE = 20;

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
        containerEventDistributorS3FileName("eventContent.fileName", true, true, false),
        containerEventDistributorS3Bucket("eventContent.bucket", true, true, false),
        containerEventOutboundIPFId("tokens.containerEventOutboundIPFId", true, true, false),
        containerEventOutboundSortKey("tokens.containerEventOutboundSortKey", true, true, false),
        annotations("annotations", false, false, false),
        messageId("eventContent.messageId", false, false, false),
        foundMatchingTransactions("tokens.foundMatchingTransactions", true, false, false),
        inboundS3FileName("eventContent.projections.inboundS3FileName", false, false, false),
        inboundS3Bucket("eventContent.bucket", true, false, false),
        pickUpMessage("messages.pickUpMessage", false, false, false),
        protoFileName("tokens.protoFileName", false, false, false),
        distributorEdiId("eventContent.projections.outboundEdiId", true, true, false),
        distributorOutboundCustomer("eventContent.projections.outboundCustomerId", true, true, false),
        distributorOutboundCreationDate("eventContent.projections.containerEventOutboundCreateDate", true, true, false),
        distributorSubscriptionHashKey("eventContent.projections.subscriptionHashKey", true, true, false),
        distributorFileName("tokens.s3DeliveryFileName", true, true, false),
        distributorIPFId("eventContent.projections.outboundIntegrationProfileFormatId", true, true, false),
        distributorOutboundSortKey("eventContent.projections.containerEventOutboundSortKey", true, true, false);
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
                                      ContainerEventService containerEventService,S3SignatureService s3SignatureService,TxTrackingConfig config) {
        this.elasticSearchUtil = elasticSearchUtil;
        this.containerEventService = containerEventService;
        this.s3SignatureService = s3SignatureService;
        this.config = config;
    }

    @Override
    public GetWorkflowsResult getSearchResults(MultivaluedMap<String, String> queryParams) {
        int totalWorkflowCount = 0;
        List<Map<String, Object>> workflowResults = Collections.emptyList();

        // Get distinct set of workflowIds
        Map<String, Map<String, Object>> workflowMap = getDistinctWorkflowsFromSearchParameters(queryParams);
        if (!workflowMap.isEmpty()) {
            // Total workflows based on search request
            totalWorkflowCount = workflowMap.size();

            // Pagination details (limit workflow list to desired page details)
            Map<String, Map<String, Object>> pagedWorkflow = paginateWorkflows(queryParams, workflowMap);
            if (!pagedWorkflow.isEmpty()) {
                workflowResults = getPagedWorkflowResults(pagedWorkflow);
            }
        }

        return new GetWorkflowsResult(totalWorkflowCount, workflowResults);
    }

    private Map<String, Map<String, Object>> getDistinctWorkflowsFromSearchParameters(MultivaluedMap<String, String> queryParams) {
        // Find workFlowIds matching search parameters
        SearchSourceBuilder searchSourceBuilder = buildQuerySearchRequest(queryParams);
        SearchResult searchResult = elasticSearchUtil.executeSearch(searchSourceBuilder);
        // Get distinct set of workflowIds
        return getContainerEventWorkflowsFromSearchResults(searchResult);
    }

    /**
     * Build ES Query based on user inputs (search parameters)
     * @param queryParams Search parameters provided by user
     * @return SearchSourceBuilder
     */
    private SearchSourceBuilder buildQuerySearchRequest(MultivaluedMap<String, String> queryParams ) {
        // Limit search to visibility components
        BoolQueryBuilder componentQuery = ElasticSearchUtil.createComponentQuery(ES_FIELDS.component.getField(), "visibility-", "ce-", "distributor");

        // Limit search by date range, default to last SEARCH_DAYS if not provided
        RangeQueryBuilder dateQuery = createStartDateRange(queryParams);
        final BoolQueryBuilder searchQuery = QueryBuilders.boolQuery()
                .must(componentQuery)
                .must(dateQuery);

        // Add search parameters
        // If requested search parameter is known (found in ES_FIELDS enum)
        // and NOT found in QUERY_PARAMETERS enum
        // then add a MUST query
        queryParams
                .forEach((searchParameter, searchValues) -> {
                    QueryBuilder parameterQuery;
                    if (ES_FIELDS.contains(searchParameter) &&
                            !QUERY_PARAMETERS.contains(searchParameter) &&
                            ((parameterQuery = createQueryForSearchParameter(searchParameter, searchValues)) != null) ) {
                        searchQuery.must(parameterQuery);
                    }
                });

        // Create Search Builder - always collect the maximum number of logs in the initial request
        return ElasticSearchUtil.createSearchSourceBuilder(searchQuery, ES_FIELDS.timestamp.getField(), SortOrder.ASC);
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
        return ElasticSearchUtil.createDateRangeQuery(ES_FIELDS.startTimestamp.getField(), startTimestamp, endTimestamp);
    }

    private QueryBuilder createQueryForSearchParameter(String queryParameterField, List<String> queryParameterValues) {
        List<String> values = ParameterUtil.splitValues(queryParameterValues, ParameterUtil.FIELD_SEPARATOR);
        ES_FIELDS searchField = ES_FIELDS.valueOf(queryParameterField);
        return (searchField.isMultiSearch())
            ? ElasticSearchUtil.createMultiMatchPhraseQuery(searchField.getField(), values)
            : ElasticSearchUtil.createSingleMatchPhraseQuery(searchField.getField(), values);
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

    private Map<String, Map<String, Object>> paginateWorkflows(MultivaluedMap<String, String> queryParams,
                                                               Map<String, Map<String, Object>> workflowMap) {
        // Pagination details (limit workflow list to desired page details)
        int from = Math.max(0, ParameterUtil.getIntegerFromQueryParameters(queryParams, QUERY_PARAMETERS.from.name(), DEFAULT_FROM));
        int size = Math.max(0, ParameterUtil.getIntegerFromQueryParameters(queryParams, QUERY_PARAMETERS.size.name(), DEFAULT_SIZE));
        return workflowMap.entrySet()
                .stream()
                .skip(from)
                .limit(size)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (x, y) -> y, LinkedHashMap::new));
    }

    private List<Map<String, Object>> getPagedWorkflowResults(Map<String, Map<String, Object>> pagedWorkflow) {
        // Collect all workflow transactions per workflow id
        // One workflowId may have many ES transactions
        // ce-splitter -> ce-transformer -> visibility-inbound -> visibility-matcher -> visibility-outbound
        List<SearchSourceBuilder> searchSourceBuilderList = pagedWorkflow.keySet()
                .stream()
                .map(this::buildWorkflowQuery)
                .collect(Collectors.toList());
        MultiSearchResult multiSearchResult = elasticSearchUtil.executeMultiSearch(searchSourceBuilderList);

        // Merge group of workflow transactions into one map
        return enrichWorkflowsFromSearchResults(pagedWorkflow, multiSearchResult);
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
                        if (component.equalsIgnoreCase(OUTBOUND_COMPONENT_KEY) && Strings.isNotBlank(messageId)) {
                            String bucket = getValueFromElasticsearchSource(source, ES_FIELDS.containerEventOutboundS3Bucket);
                            if (!bucket.endsWith("workspace")) {
                                Map<String, Map<String, String>> outboundTransactionMap = (Map<String, Map<String, String>>) containerEventResponse.getOrDefault(component, new LinkedHashMap<>());
                                Map<String, String> outboundTransaction = outboundTransactionMap.getOrDefault(messageId, new LinkedHashMap<>());
                                Arrays.stream(ES_FIELDS.values())
                                        .filter(esField -> esField.isIncludeInResponse() && esField.isOutboundWorkflow())
                                        .forEach(esField -> outboundTransaction.put(esField.name(), getValueFromElasticsearchSource(source, esField)));
                                outboundTransaction.put(ES_FIELDS.status.name(), status);
                                if (Strings.isNotBlank(getValueFromElasticsearchSource(source, ES_FIELDS.containerEventOutboundS3FileName))) {
                                    String preSignedUrl = "";
                                    try {
                                        String fileName = getValueFromElasticsearchSource(source, ES_FIELDS.containerEventOutboundS3FileName);
                                        String headerValue = "attachment; filename=" + fileName.substring(fileName.lastIndexOf('/') + 1);
                                        preSignedUrl = s3SignatureService.getPresignedUrl(bucket, fileName, headerValue);
                                    } catch (Exception ex) {
                                        log.error("Exception in S3 URL Signature " + ex);
                                    }
                                    outboundTransaction.put(WORKSPACE_FILE_URL, preSignedUrl);
                                }
                                outboundTransactionMap.put(messageId, outboundTransaction);
                                containerEventResponse.put(component, outboundTransactionMap);
                            }
                        } else if ((INBOUND_COMPONENT_KEY.equalsIgnoreCase(component) || TRANSFORMER_COMPONENT_KEY.equalsIgnoreCase(component)) && Strings.isNotBlank(messageId)) {
                            Map<String, String> componentDetails = new LinkedHashMap<>();
                            String pickUpMessage = getValueFromElasticsearchSource(source, ES_FIELDS.pickUpMessage);
                            String workspaceURL = "";
                            if (StringUtils.isNotEmpty(pickUpMessage)) {
                                ObjectMapper mapper = new ObjectMapper();
                                try {
                                    JsonNode node = mapper.readTree(pickUpMessage);
                                    String fileName = node.get("fileName").asText();
                                    String bucket = node.get("bucket").asText();
                                    workspaceURL = s3SignatureService.getPresignedUrl(bucket, fileName, null);
                                } catch (JsonProcessingException e) {
                                    log.error("Exception in S3 URL Signature " + e);
                                    //Still continue without pre signed URL
                                }
                            }
                            componentDetails.putIfAbsent(WORKSPACE_FILE_URL, workspaceURL);
                            componentDetails.put(ES_FIELDS.status.getField(), status);
                            containerEventResponse.put(component, componentDetails);
                        } else if (VISIBILITY_INBOUND_API.equalsIgnoreCase(component) && Strings.isNotBlank(messageId)) {
                            Map<String, String> componentDetails = new LinkedHashMap<>();
                            String pickUpMessage = getValueFromElasticsearchSource(source, ES_FIELDS.pickUpMessage);
                            if (StringUtils.isNotEmpty(pickUpMessage)) {
                                String s3folderName = getValueFromElasticsearchSource(source, ES_FIELDS.workflowId);
                                String s3ObjectName = getValueFromElasticsearchSource(source, ES_FIELDS.containerEventId);
                                String fileName = s3folderName + "/" + s3ObjectName + ".txt";
                                s3SignatureService.writeToS3(config.gets3WorkspaceConfig().getS3WorkSpaceBucket(), fileName, pickUpMessage);
                                String workspaceURL = s3SignatureService.getPresignedUrl(config.gets3WorkspaceConfig().getS3WorkSpaceBucket(), fileName, null);
                                componentDetails.putIfAbsent(WORKSPACE_FILE_URL, workspaceURL);
                                componentDetails.put(ES_FIELDS.status.getField(), status);
                                containerEventResponse.put(component, componentDetails);
                            }
                        } else if (VISIBILITY_INBOUND_CONSUMER.equalsIgnoreCase(component) && Strings.isNotBlank(messageId)) {
                            Map<String, String> componentDetails = new LinkedHashMap<>();
                            String fileName = getValueFromElasticsearchSource(source, ES_FIELDS.protoFileName);
                            if (StringUtils.isNotEmpty(fileName)) {
                                String bucket = getValueFromElasticsearchSource(source, ES_FIELDS.inboundS3Bucket);
                                String workspaceURL = s3SignatureService.getPresignedUrl(bucket, fileName, null);
                                componentDetails.putIfAbsent(WORKSPACE_FILE_URL, workspaceURL);
                                componentDetails.put(ES_FIELDS.status.getField(), status);
                                containerEventResponse.put(component, componentDetails);
                            }
                        }
                        else if (DISTRIBUTOR_COMPONENT_KEY.equalsIgnoreCase(component) && Strings.isNotBlank(messageId)) {
                            String fileName = getValueFromElasticsearchSource(source, ES_FIELDS.containerEventDistributorS3FileName);
                            if (StringUtils.isNotEmpty(fileName)) {
                                Map<String, Map<String, String>> outboundTransactionMap = (Map<String, Map<String, String>>) containerEventResponse.getOrDefault(OUTBOUND_COMPONENT_KEY, new LinkedHashMap<>());
                                Map<String, String> outboundTransaction = outboundTransactionMap.getOrDefault(messageId, new LinkedHashMap<>());
                                String customerFileName = getValueFromElasticsearchSource(source, ES_FIELDS.distributorFileName);
                                String bucket = getValueFromElasticsearchSource(source, ES_FIELDS.containerEventDistributorS3Bucket);
                                String workspaceURL = s3SignatureService.getPresignedUrl(bucket, fileName, customerFileName != null ? customerFileName : fileName);
                                outboundTransaction.putIfAbsent(WORKSPACE_FILE_URL, workspaceURL);
                                Arrays.stream(ES_FIELDS.values())
                                        .filter(esField -> esField.isIncludeInResponse() && esField.isOutboundWorkflow())
                                        .forEach(esField -> outboundTransaction.put(esField.name(), getValueFromElasticsearchSource(source, esField)));
                                outboundTransaction.put(ES_FIELDS.status.getField(), status);
                                outboundTransaction.put(ES_FIELDS.containerEventDistributorS3FileName.name(), customerFileName != null ? customerFileName : fileName);
                                outboundTransaction.put(ES_FIELDS.containerEventOutboundIPFId.name(), getValueFromElasticsearchSource(source, ES_FIELDS.distributorIPFId));
                                outboundTransaction.put(ES_FIELDS.containerEventOutboundSortKey.name(), getValueFromElasticsearchSource(source, ES_FIELDS.distributorOutboundSortKey));
                                outboundTransactionMap.put(OUTBOUND_COMPONENT_KEY, outboundTransaction);
                            }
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
        searchSourceBuilder.size(5000);
        searchSourceBuilder.query(workflowQuery);
        searchSourceBuilder.sort(ES_FIELDS.timestamp.getField(), SortOrder.ASC);
        return searchSourceBuilder;
    }

    private List<Map<String, Object>> enrichWorkflowsFromSearchResults(Map<String, Map<String, Object>> workflowMap, MultiSearchResult multiSearchResult) {
        Map<String, List<Map<String, Object>>> resultsAsMap = elasticSearchUtil.getResultAsMap(multiSearchResult.getJsonString(), ElasticSearchUtil.MULTI_SEARCH_RESULT_TYPE);
        if (resultsAsMap != null && !resultsAsMap.isEmpty()) {
            // list of response per workflowId query
            List<Map<String, Object>> responses = resultsAsMap.getOrDefault("responses", Collections.emptyList());
            responses.parallelStream()
                    .filter(Objects::nonNull)
                    .forEach(searchResultAsMap -> {
                        List<Map<String, Object>> hits = elasticSearchUtil.getHitsFromMap(searchResultAsMap);
                        mapSearchResultHitsTpContainerEventWorkflows(hits, workflowMap);
                    });
            workflowMap.values().parallelStream().forEach(transactionDetails -> {
                mapContainerEventDetailsToTransaction(transactionDetails);
                transformOutboundTransactionsMapToList(transactionDetails);
            });
            return new ArrayList<>(workflowMap.values());
        }
        return Collections.emptyList();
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
                value = src.get(keys[lastIndex]) != null ? src.get(keys[lastIndex]).toString() : null;
            }
        } else {
            if (source != null && source.containsKey(key.getField())) {
                value = source.get(key.getField()) != null ? source.get(key.getField()).toString() : null;
            }
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    private void mapContainerEventDetailsToTransaction(Map<String, Object> transactionFlowDetails) {
        String containerEventId = (String)transactionFlowDetails.get(ES_FIELDS.containerEventId.name());
        Map<String, Object> containerEvent = containerEventService.getContainerEventAsMap(containerEventId).orElse(Collections.emptyMap());
        if (!containerEvent.isEmpty()) {
            Map<String, Object> enrichmentProperties = (Map<String, Object>) containerEvent.getOrDefault("enrichedProperties", Collections.emptyMap());
            mapListToTransactionWorkflow(enrichmentProperties, "matchedShippingInstructions", transactionFlowDetails, "matchedSI");
            mapListToTransactionWorkflow(enrichmentProperties, "matchedBillOfLadings", transactionFlowDetails, "matchedBL");
            mapListToTransactionWorkflow(enrichmentProperties, "matchedBookings", transactionFlowDetails, "matchedBK");
            mapListToTransactionWorkflow(enrichmentProperties, "requestedRecipients", transactionFlowDetails, "recipients");
        }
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
            if (!outboundTransactions.isEmpty()) {
                transactionFlowDetails.put(OUTBOUND_COMPONENT_KEY, outboundTransactions);
            }
        }
    }
}
