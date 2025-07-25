package com.inttra.mercury.visibility.inbound.reporting;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.messaging.model.Annotation;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.inbound.config.ESTrackingConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.ClearScrollResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.unit.TimeValue;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.Scroll;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Slf4j
@Singleton
public class ContainerEventInboundErrorReportService {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final MatchQueryBuilder CE_COMPONENT_SEARCH = QueryBuilders.matchQuery("component", "ce-");
    private static final MatchQueryBuilder VISIBILITY_COMPONENT_SEARCH = QueryBuilders.matchQuery("component", "visibility-");
    private static final MatchQueryBuilder EVENT_CONTENT_EXIST_STATUS_SUCCESS = QueryBuilders.matchQuery("eventContent.exitStatus", "success");
    private static final DateTimeFormatter ES_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
    private final RestHighLevelClient restHighLevelClient;
    private final ESTrackingConfig esTrackingConfig;

    @Inject
    public ContainerEventInboundErrorReportService(RestHighLevelClient restHighLevelClient,
                                                   VisibilityInboundApplicationConfig visibilityInboundApplicationConfig) {
        this.restHighLevelClient = restHighLevelClient;
        esTrackingConfig = visibilityInboundApplicationConfig.getEsTrackingConfig();
    }

    public List<String> getInboundErrorsByScac(String scacCode, LocalDateTime startDatetime, LocalDateTime endDatetime) throws IOException {
        if (Strings.isNullOrEmpty(scacCode)) {
            throw new IllegalArgumentException("SCAC Code must be provided");
        } else if (startDatetime == null) {
            throw new IllegalArgumentException("Start datetime must be provided");
        } else if (endDatetime == null) {
            throw new IllegalArgumentException("End datetime must be provided");
        }
        MatchQueryBuilder customerMatch = QueryBuilders.matchQuery("tokens.scac", scacCode);
        BoolQueryBuilder componentSearch = QueryBuilders.boolQuery()
                .should(CE_COMPONENT_SEARCH)
                .should(VISIBILITY_COMPONENT_SEARCH)
                .minimumShouldMatch(1);
        BoolQueryBuilder excludeConditions =
                QueryBuilders.boolQuery()
                        .mustNot(EVENT_CONTENT_EXIST_STATUS_SUCCESS)
                        .mustNot(QueryBuilders.termsQuery("component.keyword",
                                "visibility-inbound-consumer",
                                "visibility-outbound",
                                "visibility-matcher",
                                "visibility-wm-inbound-processor"))
                        .mustNot(QueryBuilders.boolQuery()
                                .should(QueryBuilders.wildcardQuery("annotations.Annotations.value.keyword","*Internal server error*"))
                                .should(QueryBuilders.wildcardQuery("annotations.Annotations.value.keyword","*NetworkServicesException*"))
                                .should(QueryBuilders.wildcardQuery("annotations.Annotations.value.keyword","*RecoverableException*"))
                                .minimumShouldMatch(1))
                        .minimumShouldMatch(1);
        BoolQueryBuilder reportQuery = createReportQuery(startDatetime, endDatetime, customerMatch, componentSearch, excludeConditions);

        return getInboundErrors(reportQuery);
    }

    public List<String> getInboundErrorsByEdiId(String ediId, LocalDateTime startDatetime, LocalDateTime endDatetime) throws IOException {
        if (Strings.isNullOrEmpty(ediId)) {
            throw new IllegalArgumentException("EDI ID must be provided");
        } else if (startDatetime == null) {
            throw new IllegalArgumentException("Start datetime must be provided");
        } else if (endDatetime == null) {
            throw new IllegalArgumentException("End datetime must be provided");
        }
        MatchQueryBuilder customerMatch = QueryBuilders.matchQuery("eventContent.projections.ediId", ediId);
        BoolQueryBuilder componentSearch = QueryBuilders.boolQuery()
                .should(CE_COMPONENT_SEARCH)
                .should(VISIBILITY_COMPONENT_SEARCH)
                .minimumShouldMatch(1);
        BoolQueryBuilder excludeConditions =
                QueryBuilders.boolQuery()
                        .mustNot(EVENT_CONTENT_EXIST_STATUS_SUCCESS)
                        .mustNot(QueryBuilders.termsQuery("component.keyword",
                                "visibility-inbound-consumer",
                                "visibility-outbound",
                                "visibility-matcher",
                                "visibility-wm-inbound-processor"))
                        .mustNot(QueryBuilders.boolQuery()
                                .should(QueryBuilders.wildcardQuery("annotations.Annotations.value.keyword","*Internal server error*"))
                                .should(QueryBuilders.wildcardQuery("annotations.Annotations.value.keyword","*NetworkServicesException*"))
                                .should(QueryBuilders.wildcardQuery("annotations.Annotations.value.keyword","*RecoverableException*"))
                                .minimumShouldMatch(1))
                        .mustNot(QueryBuilders.existsQuery("eventContent.projections.targetId")) // Exclude outbound transformer events
                        .minimumShouldMatch(1);

        BoolQueryBuilder reportQuery = createReportQuery(startDatetime, endDatetime, customerMatch, componentSearch, excludeConditions);

        return getInboundErrors(reportQuery);
    }

    private BoolQueryBuilder createReportQuery(LocalDateTime startDatetime,
                                               LocalDateTime endDatetime,
                                               MatchQueryBuilder customerMatch,
                                               BoolQueryBuilder componentSearch,
                                               BoolQueryBuilder failedExitStatusSearch) {
        RangeQueryBuilder startDateRange = QueryBuilders.rangeQuery("startTimestamp")
                .from(startDatetime.format(ES_DATE_TIME_FORMAT), true)
                .to(endDatetime.format(ES_DATE_TIME_FORMAT), false);
        return QueryBuilders.boolQuery()
                .must(startDateRange)
                .must(customerMatch)
                .must(componentSearch)
                .must(failedExitStatusSearch);
    }

    private List<String> getInboundErrors(BoolQueryBuilder reportQuery) throws IOException {
        final Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1L));
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                .query(reportQuery)
                .size(esTrackingConfig.getMaxResultSize())
                .sort("timestamp", SortOrder.ASC);

        log.debug("Search request: {}", searchSourceBuilder);

        SearchRequest searchRequest = new SearchRequest()
                .source(searchSourceBuilder)
                .indices(esTrackingConfig.getIndex())
                .scroll(scroll);
        List<String> errors = new ArrayList<>();
        errors.add("File Name,Received Datetime,Interchange Control Number,Sender EDI ID," +
                "Processed Datetime,Carrier Scac,Equipment Identifier,Booking Number," +
                "BL Number,Event Location,Event Status Code,Event Date/Time,Error");
        SearchScrollRequest scrollRequest;

        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        SearchHit[] searchHits = response.getHits().getHits();
        String scrollId = response.getScrollId();
        log.debug("total hits: {}", response.getHits().totalHits);

        int counter = 1;
        while (searchHits != null && searchHits.length > 0 && ++counter <= esTrackingConfig.getMaxResults()) {
            errors.addAll(Arrays.stream(searchHits)
                    .filter(this::hasAnnotations)
                    .flatMap(this::getErrorReportRows)
                    .toList()
            );
            scrollRequest = new SearchScrollRequest(scrollId);
            scrollRequest.scroll(scroll);
            response = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
            scrollId = response.getScrollId();
            searchHits = response.getHits().getHits();
        }

        log.debug(String.format("Found %s errors", errors.size()));

        ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
        clearScrollRequest.addScrollId(scrollId);
        ClearScrollResponse clearScrollResponse = restHighLevelClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
        log.debug("Cleared scroll status {}", clearScrollResponse.isSucceeded());
        return errors;
    }

    private boolean hasAnnotations(SearchHit hit) {
        Map<String, Object> source = hit.getSourceAsMap();
        return (source != null
                && source.containsKey("annotations")
                && ((Map<String, Object>)source.get("annotations")).containsKey("Annotations")
        );
    }

    private Stream<String> getErrorReportRows(SearchHit hit) {
        Map<String, Object> source = hit.getSourceAsMap();
        Map<String, Object> eventContent = (Map<String, Object>)source.get("eventContent");
        if (eventContent == null) {
            return Stream.empty();
        }
        Map<String, String> projections = (Map<String, String>)eventContent.get("projections");
        if (projections == null) {
            return Stream.empty();
        }
        Map<String, String> tokens = (Map<String, String>)source.get("tokens");
        if (tokens == null) {
            return Stream.empty();
        }

        String processedDateTime = (String)source.getOrDefault("timestamp", LocalDateTime.now().format(ES_DATE_TIME_FORMAT));

        String s3Filename = projections.getOrDefault(MetaData.Projection.INBOUND_S3_FILENAME, "");
        String filename = s3Filename.substring(s3Filename.lastIndexOf("/") + 1);
        String receivedDateTime = projections.getOrDefault(MetaData.Projection.S3_EVENT_CREATED_TIME, "");
        String ctrlNumber = projections.getOrDefault(MetaData.Projection.INTERCHANGE_CONTROL_REFERENCENUMBER, "");
        String senderEdiId = projections.getOrDefault(MetaData.Projection.EDIID, "");

        String scac = tokens.getOrDefault(ProcessingConstants.SCAC, "");
        String bookingRef = tokens.getOrDefault(ProcessingConstants.CARRIER_BK_REF, "");
        String blRef = tokens.getOrDefault(ProcessingConstants.BILL_OF_LADING_REF, "");
        String eventLoc = tokens.getOrDefault(ProcessingConstants.STATUS_EVENT_LOCATION, "");
        String eventStatus = tokens.getOrDefault(ProcessingConstants.STATUS_EVENT_CODE, "");
        String eventDate = reformatDateString(tokens.getOrDefault(ProcessingConstants.STATUS_EVENT_DATE, ""));
        String container = tokens.getOrDefault(ProcessingConstants.EQUIPMENT_IDENTIFIER, "");

        List<Annotation> getAnnotationList = getAnnotationList(source);
        return getAnnotationList
                .stream()
                .map(annotation -> String.join(",",
                        filename,
                        receivedDateTime,
                        ctrlNumber,
                        senderEdiId,
                        processedDateTime,
                        scac,
                        container,
                        bookingRef,
                        blRef,
                        eventLoc,
                        eventStatus,
                        eventDate,
                        annotation.getValue()));
    }

    private List<Annotation> getAnnotationList(Map<String, Object> source) {
        try {
            // Convert List<Object> to List<Annotation> and return Stream of  Annotation
            List<Object> annotationList = (List<Object>) ((Map<String, Object>) source.get("annotations")).get("Annotations");
            if (annotationList != null) {
                List<Annotation> annotations = OBJECT_MAPPER.convertValue(annotationList, new TypeReference<List<Annotation>>() {});
                if (annotations != null) {
                    return annotations;
                }
            }
        } catch (Exception e) {
            log.error("Did not find Annotations from Hit Entry {}", source,  e);
        }
        return Collections.emptyList();
    }

    private String reformatDateString(String datetime) {
        if (datetime.length() == 8) {
            return datetime.substring(0,4) + "-" + datetime.substring(4,6) + "-" + datetime.substring(6);
        } else if (datetime.length() == 12) {
            return datetime.substring(0,4) + "-" + datetime.substring(4,6) + "-" + datetime.substring(6,8) + " " +
                    datetime.substring(8,10) + ":" + datetime.substring(10) ;
        } else if (datetime.length() == 14) {
            return datetime.substring(0,4) + "-" + datetime.substring(4,6) + "-" + datetime.substring(6,8) + " " +
                    datetime.substring(8,10) + ":" + datetime.substring(10,12) + ":" + datetime.substring(12);
        } else {
            return datetime;
        }
    }
}