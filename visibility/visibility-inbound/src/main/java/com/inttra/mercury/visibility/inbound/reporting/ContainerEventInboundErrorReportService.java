package com.inttra.mercury.visibility.inbound.reporting;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.Annotation;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.inbound.config.ESTrackingConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import com.inttra.mercury.visibility.inbound.reporting.model.ErrorReportRequest;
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
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class ContainerEventInboundErrorReportService {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final BoolQueryBuilder COMPONENT_SEARCH =
            QueryBuilders.boolQuery()
                    .should(QueryBuilders.matchQuery("component", "ce-"))
                    .should(QueryBuilders.matchQuery("component", "visibility-"));
    private static final BoolQueryBuilder NOT_SUCCESS_SEARCH =
            QueryBuilders.boolQuery()
                    .should(QueryBuilders.boolQuery().mustNot(QueryBuilders.matchQuery("eventContent.exitStatus", "success")))
                    .should(QueryBuilders.boolQuery().mustNot(QueryBuilders.matchQuery("status", "success")))
                    .minimumShouldMatch(2);
    private static final DateTimeFormatter ES_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
    private final RestHighLevelClient restHighLevelClient;
    private final ESTrackingConfig esTrackingConfig;

    @Inject
    public ContainerEventInboundErrorReportService(RestHighLevelClient restHighLevelClient,
                                                   VisibilityInboundApplicationConfig visibilityInboundApplicationConfig) {
        this.restHighLevelClient = restHighLevelClient;
        esTrackingConfig = visibilityInboundApplicationConfig.getEsTrackingConfig();
    }

    public List<String> getInboundErrors(ErrorReportRequest errorReportRequest) throws IOException {
        List<String> errors = new ArrayList<>();
        SearchScrollRequest scrollRequest;
        final Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1L));
        log.debug("Collecting report data for SCAC Code {}", errorReportRequest.getScacCode());

        SearchRequest searchRequest = createSearchRequest(errorReportRequest, scroll);
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        SearchHit[] searchHits = response.getHits().getHits();
        String scrollId = response.getScrollId();
        log.debug("total hits: " + response.getHits().totalHits);

        int counter = 1;
        while (searchHits != null && searchHits.length > 0 && ++counter <= esTrackingConfig.getMaxResults()) {
            errors.addAll(Arrays.stream(searchHits)
                    .filter(this::hasAnnotations)
                    .flatMap(this::getErrorReportRows)
                    .collect(Collectors.toList())
            );
            scrollRequest = new SearchScrollRequest(scrollId);
            scrollRequest.scroll(scroll);
            response = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
            scrollId = response.getScrollId();
            searchHits = response.getHits().getHits();
        }

        log.debug(String.format("Found %s errors for SCAC Code %s", errors.size(), errorReportRequest.getScacCode()));

        ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
        clearScrollRequest.addScrollId(scrollId);
        ClearScrollResponse clearScrollResponse = restHighLevelClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
        log.debug(String.format("Cleared scroll status %s for SCAC Codes %s", clearScrollResponse.isSucceeded(), errorReportRequest.getScacCode()));
        return errors;
    }

    private SearchRequest createSearchRequest(ErrorReportRequest errorReportRequest, Scroll scroll) {
        LocalDateTime endDateTime = (errorReportRequest.getEndDate() == null)
                ? LocalDate.now(Clock.systemUTC()).atStartOfDay()
                : errorReportRequest.getEndDate().atStartOfDay();
        LocalDateTime startDateTime = (errorReportRequest.getStartDate() == null)
                ? endDateTime.minusDays(1)
                : errorReportRequest.getStartDate().atStartOfDay();
        RangeQueryBuilder startDateRange = QueryBuilders.rangeQuery("startTimestamp")
                .from(startDateTime.format(ES_DATE_TIME_FORMAT), true)
                .to(endDateTime.format(ES_DATE_TIME_FORMAT), false);
        MatchQueryBuilder customerMatch = QueryBuilders.matchQuery("tokens.scac", errorReportRequest.getScacCode());
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(startDateRange)
                .must(customerMatch)
                .must(COMPONENT_SEARCH)
                .must(NOT_SUCCESS_SEARCH);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                .query(boolQuery)
                .size(esTrackingConfig.getMaxResultSize())
                .sort("timestamp", SortOrder.ASC);

        return new SearchRequest()
                .source(searchSourceBuilder)
                .indices(esTrackingConfig.getIndex())
                .scroll(scroll);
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

        String filename = projections.getOrDefault(MetaData.Projection.ORIGINAL_FILENAME, "");
        String ctrlNumber = projections.getOrDefault(MetaData.Projection.INTERCHANGE_CONTROL_REFERENCENUMBER, "");
        String receivedDateTime = projections.getOrDefault(MetaData.Projection.INFTPFILEPICKUPTIME, "");
        String senderEdiId = projections.getOrDefault(MetaData.Projection.EDIID, "");

        String scac = tokens.getOrDefault(ProcessingConstants.SCAC, "");
        String bookingRef = tokens.getOrDefault(ProcessingConstants.CARRIER_BK_REF, "");
        String blRef = tokens.getOrDefault(ProcessingConstants.BILL_OF_LADING_REF, "");
        String eventLoc = tokens.getOrDefault(ProcessingConstants.STATUS_EVENT_LOCATION, "");
        String eventStatus = tokens.getOrDefault(ProcessingConstants.STATUS_EVENT_CODE, "");
        String eventDate = tokens.getOrDefault(ProcessingConstants.STATUS_EVENT_DATE, "");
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

}
