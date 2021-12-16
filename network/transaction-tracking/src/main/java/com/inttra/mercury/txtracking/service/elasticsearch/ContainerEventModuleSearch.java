package com.inttra.mercury.txtracking.service.elasticsearch;

import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import com.inttra.mercury.txtracking.model.MetaData;
import com.inttra.mercury.txtracking.networkServices.ContainerEventService;
import io.searchbox.core.MultiSearchResult;
import io.searchbox.core.SearchResult;
import io.searchbox.params.Parameters;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import javax.inject.Inject;
import javax.ws.rs.core.MultivaluedMap;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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
        containerEventOutboundCustomer,
        failed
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

    private static final int DEFAULT_FROM = 0;
    private static final int DEFAULT_SIZE = 100;
    private static final String ES_INDEX = "txtrack-event-*";

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss.SS");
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
        Set<String> inboundWorkflows = findWorkflowIds(queryParams);
        return enrichWorkflows(inboundWorkflows);
    }

    private Set<String> findWorkflowIds(MultivaluedMap<String, String> queryParams) {
        SearchSourceBuilder searchSourceBuilder = buildQuerySearchRequest(queryParams);
        SearchResult searchResult = elasticSearchUtil.executeSearch(searchSourceBuilder, ES_INDEX);
        return getWorkflowIds(searchResult);
    }

    /**
     * Build ES Query based on user inputs (search parameters)
     * @param queryParams Search parameters provided by user
     * @return SearchSourceBuilder
     */
    private SearchSourceBuilder buildQuerySearchRequest(MultivaluedMap<String, String> queryParams) {
        // Create Search Builder, defaulting FROM and SIZE
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        setFrom(searchSourceBuilder, queryParams);
        setSize(searchSourceBuilder, queryParams);

        // Always add component and date ranger query
        BoolQueryBuilder componentQuery = createVisibilityComponentQuery("visibility-", "ce-");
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

        // Add query to Search Builder
        searchSourceBuilder.query(searchQuery);
        log.debug("Search Builder = {}", searchSourceBuilder);
        return searchSourceBuilder;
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
                    return hit.getOrDefault(ES_FIELDS.workflowId.getField(), "").toString();
                })
                .collect(Collectors.toSet());
    }

    /**
     * For each workflowid, get the end to end transaction flow
     * @param workflowIds - Set of workflowids
     * @return GetWorkflowsResult - End to end details for each transaction
     */
    private GetWorkflowsResult enrichWorkflows(Set<String> workflowIds) {
        List<SearchSourceBuilder> searchSourceBuilderList = workflowIds
                .stream()
                .map(this::buildWorkflowQuery)
                .collect(Collectors.toList());
        MultiSearchResult multiSearchResult = elasticSearchUtil.executeMultiSearch(searchSourceBuilderList, ES_INDEX );

        return mapWorkflowIds(multiSearchResult);
    }

    /**
     * Build ES Query for the given workflowId
     * @param workflowId WorkflowId for a container event transaction
     * @return SearchSourceBuilder
     */
    private SearchSourceBuilder buildWorkflowQuery(String workflowId) {
        // Create Search Builder, defaulting FROM and SIZE
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        setFrom(searchSourceBuilder, null);
        setSize(searchSourceBuilder, null);

        // Always add component and date ranger query
        BoolQueryBuilder workflowQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.matchPhraseQuery(ES_FIELDS.workflowId.getField(), workflowId));

        // Add query to Search Builder
        searchSourceBuilder.query(workflowQuery);
        searchSourceBuilder.sort(ES_FIELDS.timestamp.getField(), SortOrder.ASC);
        log.debug("Search Builder = {}", searchSourceBuilder);
        return searchSourceBuilder;
    }

    private void setFrom(SearchSourceBuilder searchSourceBuilder, MultivaluedMap<String, String> queryParams) {
        String from = ParameterUtil.getFirstNonNullValueFromQueryParameters(Parameters.FROM, queryParams);
        if (StringUtils.isNumeric(from)) {
            searchSourceBuilder.from(Integer.parseInt(from));
        } else {
            searchSourceBuilder.from(DEFAULT_FROM);
        }
    }

    private void setSize(SearchSourceBuilder searchSourceBuilder, MultivaluedMap<String, String> queryParams) {
        String size = ParameterUtil.getFirstNonNullValueFromQueryParameters(Parameters.SIZE, queryParams);
        if (StringUtils.isNumeric(size)) {
            searchSourceBuilder.size(Integer.parseInt(size));
        } else {
            searchSourceBuilder.size(DEFAULT_SIZE);
        }
    }

    private BoolQueryBuilder createVisibilityComponentQuery(String ... componentNames) {
        BoolQueryBuilder componentQuery = new BoolQueryBuilder();
        for (String componentName : componentNames) {
            componentQuery.should(QueryBuilders.matchPhraseQuery(ES_FIELDS.component.getField(), componentName));
        }
        return componentQuery;
    }

    private RangeQueryBuilder createStartDateRange(MultivaluedMap<String, String> queryParams) {
        String startTimestamp = getTimestamp(QUERY_PARAMETERS.startTimestamp.name(), queryParams,  LocalDateTime.now(Clock.systemUTC()).minusDays(7));
        String endTimestamp = getTimestamp(QUERY_PARAMETERS.endTimestamp.name(), queryParams,  LocalDateTime.now(Clock.systemUTC()));
        return QueryBuilders
                .rangeQuery(ES_FIELDS.startTimestamp.getField())
                .gte(startTimestamp)
                .to(endTimestamp);
    }

    private String getTimestamp(String timestampKey, MultivaluedMap<String, String> queryParams, LocalDateTime defaultTimestamp) {
        String timestamp = ParameterUtil.getFirstNonNullValueFromQueryParameters(timestampKey, queryParams);
        LocalDateTime localDateTime = null;
        try {
            if (StringUtils.isNotBlank(timestamp)) {
                localDateTime = LocalDateTime.parse(timestamp, TIMESTAMP_FORMATTER);
            }
        } catch (DateTimeParseException e) {
            log.warn("Invalid date {}, expecting in format {}", timestamp, TIMESTAMP_FORMATTER);
        }
        return ((localDateTime == null) ? defaultTimestamp.format(TIMESTAMP_FORMATTER) : timestamp) + ".00";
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

    private GetWorkflowsResult mapWorkflowIds(MultiSearchResult multiSearchResult) {
        GetWorkflowsResult workflowsResult = new GetWorkflowsResult();
        Map<String, List<Map<String, Object>>> resultsAsMap = elasticSearchUtil.getResultAsMap(multiSearchResult.getJsonString(), elasticSearchUtil.MULTI_SEARCH_RESULT_TYPE);
        if (resultsAsMap != null && !resultsAsMap.isEmpty()) {
            List<Map<String, Object>> responses = resultsAsMap.getOrDefault("responses", Collections.emptyList());
            List transactionFlow = responses.stream()
                    .map(response -> mapTransaction(response))
                    .collect(Collectors.toList());
            workflowsResult.setTotal(transactionFlow.size());
            workflowsResult.setWorkflows(transactionFlow);
        }
        return workflowsResult;
    }

    private Map<String, String> mapTransaction(Map<String, Object> searchResult) {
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
