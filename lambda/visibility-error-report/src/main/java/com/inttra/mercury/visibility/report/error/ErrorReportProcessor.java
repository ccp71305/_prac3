package com.inttra.mercury.visibility.report.error;

import com.amazonaws.auth.AWS4Signer;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.http.AWSRequestSigningApacheInterceptor;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.base.Strings;
import com.inttra.mercury.visibility.report.Utils;
import com.inttra.mercury.visibility.report.error.model.Annotation;
import com.inttra.mercury.visibility.report.error.model.ErrorReportParameters;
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
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ErrorReportProcessor {
    private enum ERROR_REPORT {
        SCAC,
        EDI
    }

    private static final String EDI_ID_KEY = "ediId";
    private static final String EDI_EMAIL_KEY = "ediIdEmailAddress";
    private static final String SCAC_KEY = "scacCode";
    private static final String SCAC_EMAIL_KEY = "scacEmailAddress";
    private static final String ES_INDEX_KEY = "esIndex";
    private static final String START_DATE_KEY = "startDate";
    private static final String END_DATE_KEY = "endDate";
    private static final int BATCH_SIZE = 3000;
    private static final int ES_REQUEST_LIMIT = 100;
    private static final BoolQueryBuilder COMPONENT_SEARCH =
            QueryBuilders.boolQuery()
                    .should(QueryBuilders.matchQuery("component", "ce-"))
                    .should(QueryBuilders.matchQuery("component", "visibility-"));
    private static final BoolQueryBuilder NOT_SUCCESS_SEARCH =
            QueryBuilders.boolQuery()
                    .should(QueryBuilders.boolQuery().mustNot(QueryBuilders.matchQuery("eventContent.exitStatus", "success")))
                    .should(QueryBuilders.boolQuery().mustNot(QueryBuilders.matchQuery("status", "success")))
                    .minimumShouldMatch(2);
    private static final DateTimeFormatter REPORT_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
    private static final String REPORT_ES_INDEX = "txtrack-event-*";

    private String elasticSearchUrl = Utils.getenv("elasticsearchendpointurl", x -> x);
    private String awsRegion = Utils.getenv("awsregion", x -> x, "us-east-1");
    private String elasticSearchServiceName = Utils.getenv("elasticsearchservicename", x -> x, "es");
    private AWSCredentialsProvider credentialsProvider = new DefaultAWSCredentialsProviderChain();
    private AWS4Signer signer = Utils.createAWS4Signer(elasticSearchServiceName, awsRegion);
    private AWSRequestSigningApacheInterceptor interceptor = Utils.createAWSRequestSigningApacheInterceptor(elasticSearchServiceName, signer, credentialsProvider);

    public void handleRequest(SNSEvent snsEvent, Context context) {
        LambdaLogger logger = context.getLogger();
        if (snsEvent != null && snsEvent.getRecords() != null) {
            try (RestHighLevelClient esClient = Utils.createElasticSearchClient(elasticSearchUrl, interceptor);) {
                for (SNSEvent.SNSRecord snsRecord: snsEvent.getRecords()) {
                    if (snsRecord != null &&
                            snsRecord.getSNS() != null &&
                            snsRecord.getSNS().getMessage() != null &&
                            snsRecord.getSNS().getMessage().trim().length() > 0) {
                        Map<String, String> requestParams = Utils.fromJson(Utils.OBJECT_MAPPER, snsRecord.getSNS().getMessage(), new TypeReference<Map<String, String>>() {});
                        if (requestParams != null) {
                            ErrorReportParameters errorReportParameters = new ErrorReportParameters();
                            errorReportParameters.setEdiId(requestParams.get(EDI_ID_KEY));
                            errorReportParameters.setEdiIdEmailAddress(requestParams.get(EDI_EMAIL_KEY));
                            errorReportParameters.setScacCode(requestParams.get(SCAC_KEY));
                            errorReportParameters.setScacEmailAddress(requestParams.get(SCAC_EMAIL_KEY));

                            errorReportParameters.setStartDatetime(getDateTime(requestParams.get(START_DATE_KEY), -1));
                            errorReportParameters.setEndDatetime(getDateTime(requestParams.get(START_DATE_KEY), 0));

                            errorReportParameters.setElasticSearchIndex(requestParams.getOrDefault(ES_INDEX_KEY, REPORT_ES_INDEX));

                            if (isValidInput(errorReportParameters) && sendReports(errorReportParameters, esClient, logger)) {
                                logger.log(String.format("Sent T&T Error report for SCAC CODE %s and/or EDI ID %s",errorReportParameters.getScacCode(), errorReportParameters.getEdiId()));
                            } else {
                                logger.log(String.format("FAILED to Send T&T Error report for SCAC CODE %s or EDI ID %s",errorReportParameters.getScacCode(), errorReportParameters.getEdiId()));
                            }
                        }
                    }
                };
            } catch (Exception ex) {
                StringWriter sw = new StringWriter();
                PrintWriter pw = new PrintWriter(sw);
                ex.printStackTrace(pw);
                logger.log("Failed to process SNS event: " + sw);
            }
        }
    }

    private String getDateTime(String inputDate, int minusDays) {
        LocalDateTime dateTime;
        if (Strings.isNullOrEmpty(inputDate)) {
            dateTime = LocalDate.now(Clock.systemUTC()).minusDays(minusDays).atStartOfDay();
        } else {
            try {
                dateTime = LocalDateTime.parse(inputDate, REPORT_DATE_TIME);
            } catch (Exception e) {
                String dateType =  (minusDays == 0) ? "start" : "end";
                throw new IllegalArgumentException(String.format("Invalid %s datetime %s - %s", dateType, inputDate, e.getMessage()), e);
            }
        }
        return dateTime.format(REPORT_DATE_TIME);
    }

    private void setEndDateTime(Map<String, String> requestParams, ErrorReportParameters errorReportParameters) {
        String inputEndDateTime = requestParams.get(END_DATE_KEY);
        LocalDateTime endDateTime;
        if (Strings.isNullOrEmpty(inputEndDateTime)) {
            endDateTime = LocalDate.now(Clock.systemUTC()).atStartOfDay();
        } else {
            try {
                endDateTime = LocalDateTime.parse(inputEndDateTime, REPORT_DATE_TIME);
            } catch (Exception e) {
                throw new IllegalArgumentException(String.format("Invalid end datetime %s - %s", inputEndDateTime, e.getMessage()), e);
            }
        }
        errorReportParameters.setEndDatetime(endDateTime.format(REPORT_DATE_TIME));
    }

    private boolean isValidInput(ErrorReportParameters errorReportParameters) {
        boolean missingScac = true;
        boolean missingEdiid = true;

        if (!Strings.isNullOrEmpty(errorReportParameters.getScacCode())) {
            missingScac = false;
            if (Strings.isNullOrEmpty(errorReportParameters.getScacEmailAddress())) {
                throw new IllegalArgumentException("Missing SCAC email address");
            }
        }

        if (!Strings.isNullOrEmpty(errorReportParameters.getEdiId())) {
            missingEdiid = false;
            if (Strings.isNullOrEmpty(errorReportParameters.getEdiIdEmailAddress())) {
                throw new IllegalArgumentException("Missing EDI ID email address");
            }
        }

        if (missingEdiid && missingScac) {
            throw new IllegalArgumentException("Must provide a value for EDI ID ir SCAC. Both were not provided");
        }

        return true;
    }

    private boolean sendReports(ErrorReportParameters errorReportParameters, RestHighLevelClient esClient, LambdaLogger logger) throws IOException {
        List<String> errors = collectErrors(errorReportParameters, esClient, logger, ERROR_REPORT.SCAC);
        if (errors.size() > 0) {
            emailReport(errors, errorReportParameters.getScacEmailAddress());
        }

        errors = collectErrors(errorReportParameters, esClient, logger, ERROR_REPORT.EDI);
        if (errors.size() > 0) {
            emailReport(errors, errorReportParameters.getEdiIdEmailAddress());
        }
        return true;
    }

    private List<String> collectErrors(ErrorReportParameters errorReportParameters, RestHighLevelClient esClient, LambdaLogger logger, ERROR_REPORT errorReport) throws IOException {
        List<String> errors = new ArrayList<>();
        SearchScrollRequest scrollRequest;
        final Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1L));
        String reportType = String.format("%s %s",
                (ERROR_REPORT.SCAC == errorReport)?"SCAC CODE:":"EDI ID:",
                (ERROR_REPORT.SCAC == errorReport)?errorReportParameters.getScacCode():errorReportParameters.getEdiId());
        logger.log("Collecting report data for " + reportType);

        SearchRequest searchRequest = createSearchRequest(errorReportParameters, scroll, errorReport);
        SearchResponse response = esClient.search(searchRequest, RequestOptions.DEFAULT);
        SearchHit[] searchHits = response.getHits().getHits();
        String scrollId = response.getScrollId();
        logger.log("total hits: " + response.getHits().totalHits);

        int counter = 1;
        while (searchHits != null && searchHits.length > 0 && ++counter <= ES_REQUEST_LIMIT) {
            errors.addAll(Arrays.stream(searchHits)
                    .flatMap(hit -> {
                        Map<String, Object> source = hit.getSourceAsMap();
                        if (source == null
                                || !source.containsKey("annotations")
                                || !((Map<String, Object>)source.get("annotations")).containsKey("Annotations")
                        ) {
                            return Stream.empty();
                        }
                        List<Object> annotationList = (List<Object>)((Map<String, Object>)source.get("annotations")).get("Annotations");
                        if (annotationList != null && annotationList.size() > 1) {
                            List<Annotation> annotations = Utils.OBJECT_MAPPER.convertValue(annotationList, new TypeReference<List<Annotation>>() {});
                            if (annotations != null && annotations.size() > 1) {
                                return annotations.stream();
                            }
                        }
                        return Stream.empty();
                    })
                    .map(Annotation::getValue)
                    .collect(Collectors.toList())
            );
            scrollRequest = new SearchScrollRequest(scrollId);
            scrollRequest.scroll(scroll);
            response = esClient.scroll(scrollRequest, RequestOptions.DEFAULT);
            scrollId = response.getScrollId();
            searchHits = response.getHits().getHits();
        }

        logger.log(String.format("Found %s errors for %s", errors.size(), reportType));

        ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
        clearScrollRequest.addScrollId(scrollId);
        ClearScrollResponse clearScrollResponse = esClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
        logger.log(String.format("Cleared scroll status %s for %s", clearScrollResponse.isSucceeded(), reportType));
        return errors;
    }

    private SearchRequest createSearchRequest(ErrorReportParameters errorReportParameters, Scroll scroll, ERROR_REPORT errorReport) {
        RangeQueryBuilder startDateRange = QueryBuilders.rangeQuery("startTimestamp")
                .from(errorReportParameters.getStartDatetime(), true)
                .to(errorReportParameters.getEndDatetime(), false);
        MatchQueryBuilder customerMatch = (ERROR_REPORT.SCAC == errorReport)
                ? QueryBuilders.matchQuery("tokens.scac", errorReportParameters.getScacCode())
                : QueryBuilders.matchQuery("eventContent.projections.ediId", errorReportParameters.getEdiId());
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(startDateRange)
                .must(customerMatch)
                .must(COMPONENT_SEARCH)
                .must(NOT_SUCCESS_SEARCH);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                .query(boolQuery)
                .size(BATCH_SIZE)
                .sort("timestamp", SortOrder.ASC);

        return new SearchRequest()
                .source(searchSourceBuilder)
                .indices(errorReportParameters.getElasticSearchIndex())
                .scroll(scroll);
    }

    //TODO: implement email
    private void emailReport(List<String> errors, String emailAddress) {

    }
}
