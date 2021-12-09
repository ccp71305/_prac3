package com.inttra.mercury.txtracking.service.elasticsearch;

import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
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
        inboundS3FileName,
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
        scac("tokens.scac"),
        inboundFilename("eventContent.projections.inboundS3FileName"),
        interchangeControlReferenceNumber("eventContent.projections.interchangeControlReferenceNumber"),
        documentControlNumber("eventContent.projections.documentControlNumber"),
        carrierBookingReference("tokens.carrierBookingReference"),
        billOfLadingReferences("tokens.billOfLadingReferences"),
        statusEventCode("tokens.statusEventCode"),
        containerEventId("tokens.containerEventId"),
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
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss");
    private static final Map<String, String> MULTI_VALUE_SEARCH_PARAMETERS = Map.of(
            QUERY_PARAMETERS.inboundS3FileName.name(), ES_FIELDS.inboundFilename.getField(),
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
        SearchResult searchResult = elasticSearchUtil.executeSearch(searchSourceBuilder, "txtrack-event-*");
        return mapResults(searchResult);
    }

    private SearchSourceBuilder buildESSearchRequest(MultivaluedMap<String, String> queryParams) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        setFrom(searchSourceBuilder, queryParams);
        setSize(searchSourceBuilder, queryParams);

        BoolQueryBuilder componentQuery = createVisibilityComponentQuery();
        RangeQueryBuilder dateQuery = createStartDateRange(queryParams);

        List<BoolQueryBuilder> multiValueQuery = MULTI_VALUE_SEARCH_PARAMETERS.entrySet()
                .stream()
                .map(entry -> {
                    return createMultiMatchPhraseQuery(entry.getKey(), queryParams, entry.getValue());
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        final BoolQueryBuilder searchQuery = QueryBuilders
                .boolQuery()
                .must(componentQuery)
                .must(dateQuery);
        multiValueQuery.forEach(searchQuery::must);
        searchSourceBuilder.query(searchQuery);
        return searchSourceBuilder;
    }

    //TODO: perform proper mapping
    private GetWorkflowsResult mapResults(SearchResult searchResult) {
        List<Map<String, Object>> hits = elasticSearchUtil.getHitsFromJson(searchResult);
        List transactions = hits.stream()
                .map(hit -> (Map<String, Object>) hit.get(ElasticSearchUtil.SOURCE))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return  new GetWorkflowsResult(searchResult.getTotal(), transactions);
    }

    private void setFrom(SearchSourceBuilder searchSourceBuilder, MultivaluedMap<String, String> queryParams) {
        String from = ParameterUtil.getFirstNonNullValueFromQueryParameters(Parameters.FROM, queryParams);
        if (StringUtils.isNumeric(from)) {
            searchSourceBuilder.from(Integer.parseInt(from));
        } else {
            searchSourceBuilder.from(0);
        }
    }

    private void setSize(SearchSourceBuilder searchSourceBuilder, MultivaluedMap<String, String> queryParams) {
        String size = ParameterUtil.getFirstNonNullValueFromQueryParameters(Parameters.SIZE, queryParams);
        if (StringUtils.isNumeric(size)) {
            searchSourceBuilder.size(Integer.parseInt(size));
        } else {
            searchSourceBuilder.size(100);
        }
    }

    private BoolQueryBuilder createVisibilityComponentQuery() {
        return new BoolQueryBuilder()
                .should(QueryBuilders.matchPhraseQuery(ES_FIELDS.component.getField(), "visibility-inbound"));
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

}
