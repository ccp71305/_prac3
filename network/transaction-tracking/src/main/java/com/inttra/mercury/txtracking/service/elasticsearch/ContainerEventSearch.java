package com.inttra.mercury.txtracking.service.elasticsearch;

import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import io.searchbox.core.MultiSearchResult;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import io.searchbox.params.Parameters;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;

import javax.inject.Inject;
import javax.ws.rs.core.MultivaluedMap;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class ContainerEventSearch implements ModuleSearch {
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
        containerEventOutboundCustomer("tokens.containerEventOutboundCustomer")
        ;

        private String field;
        ES_FIELDS(String field) {
            this.field = field;
        }

        public String getField() {
            return field;
        }
    }

    public enum RESULT_FIELDS {
        splitterFailure,
        transformerFailure,
        validationFailure,
        lastPendingDatetime,
        matchedBookings,
        matchedShippingInstructions,
        matchedBillOfLadings,
        requestedCompanyId,
        recipientCompanyIds,
        outboundCustomerId,
        outboundEdiId,
        customerSubscriptionKey,
        gisStagingFilename,
        gisStagingFileCreateDatetime
    }
    private static final int DEFAULT_FROM = 0;
    private static final int DEFAULT_SIZE = 100;
    private static final String ES_INDEX = "txtrack-event-*";

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss");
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

    @Inject
    public ContainerEventSearch(ElasticSearchUtil elasticSearchUtil) {
        this.elasticSearchUtil = elasticSearchUtil;
    }

    @Override
    public GetWorkflowsResult getSearchResults(MultivaluedMap<String, String> queryParams) {
        SearchSourceBuilder searchSourceBuilder = buildESSearchRequest(queryParams);
        SearchResult searchResult = elasticSearchUtil.executeSearch(searchSourceBuilder, ES_INDEX);
        GetWorkflowsResult result = mapInbound(searchResult);
        return enrichResult(result);
    }

    private SearchSourceBuilder buildESSearchRequest(MultivaluedMap<String, String> queryParams) {
        // Create Search Builder, defaulting FROM and SIZE
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        setFrom(searchSourceBuilder, queryParams);
        setSize(searchSourceBuilder, queryParams);

        // Always add component and date ranger query
        BoolQueryBuilder componentQuery = createVisibilityComponentQuery("visibility-inbound");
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

    private GetWorkflowsResult mapInbound(SearchResult searchResult) {
        List<Map<String, Object>> hits = elasticSearchUtil.getHitsFromJson(searchResult);
        List transactions = hits.stream()
                .map(hit -> (Map<String, Object>) hit.get(ElasticSearchUtil.SOURCE))
                .filter(Objects::nonNull)
                .map(hit -> {
                    Map<String, String> row = new LinkedHashMap<>();
                    copyValue(hit, row, ES_FIELDS.originalFileName);
                    copyValue(hit, row, ES_FIELDS.interchangeControlReferenceNumber);
                    copyValue(hit, row, ES_FIELDS.documentControlNumber);
                    copyValue(hit, row, ES_FIELDS.mftId);
                    copyValue(hit, row, ES_FIELDS.inftpfilepickuptime);
                    copyValue(hit, row, ES_FIELDS.xlogId);
                    copyValue(hit, row, ES_FIELDS.ediId);
                    copyValue(hit, row, ES_FIELDS.integrationProfileId);
                    copyValue(hit, row, ES_FIELDS.integrationProfileFormatId);
                    copyValue(hit, row, ES_FIELDS.containerEventId);
                    copyValue(hit, row, ES_FIELDS.statusEventCode);
                    copyValue(hit, row, ES_FIELDS.statusEventDate);
                    copyValue(hit, row, ES_FIELDS.equipmentIdentifier);
                    copyValue(hit, row, ES_FIELDS.statusEventLocation);
                    copyValue(hit, row, ES_FIELDS.scac);
                    copyValue(hit, row, ES_FIELDS.billOfLadingReferences);
                    copyValue(hit, row, ES_FIELDS.carrierBookingReference);
                    return row;
                })
                .collect(Collectors.toList());
        return  new GetWorkflowsResult(searchResult.getTotal(), transactions);
    }

    private void copyValue(Map<String, Object> source, Map<String, String> destination, ES_FIELDS key) {
        destination.put(key.name(), source.get(key.getField()).toString());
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

    private BoolQueryBuilder createVisibilityComponentQuery(String componentName) {
        return new BoolQueryBuilder()
                .should(QueryBuilders.matchPhraseQuery(ES_FIELDS.component.getField(), componentName));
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
    private GetWorkflowsResult enrichResult(GetWorkflowsResult result) {
        List<Map<String, String>> workflows = (List<Map<String, String>>)result.getWorkflows();
        List<Search> searches = workflows.stream()
                .map(row -> {
                    Map<String, String> inbound = (Map<String, String>) row;
                    SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
                    searchSourceBuilder.from(DEFAULT_FROM);
                    searchSourceBuilder.size(DEFAULT_SIZE);
                    BoolQueryBuilder query = new BoolQueryBuilder()
                            .must(QueryBuilders.matchPhraseQuery(ES_FIELDS.component.getField(), "visibility-outbound"))
                            .must(QueryBuilders.matchPhraseQuery(ES_FIELDS.containerEventId.getField(), inbound.get(ES_FIELDS.containerEventId.name())));
                    searchSourceBuilder.query(query);
                    return new Search.Builder(searchSourceBuilder.toString())
                            .addIndex(ES_INDEX)
                            .build();
                })
                .collect(Collectors.toList());
        MultiSearchResult multiSearchResult = elasticSearchUtil.executeMultiSearch(searches);

    }

}
