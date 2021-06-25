package com.inttra.mercury.visibility.report.error;

import com.amazonaws.auth.AWS4Signer;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.http.AWSRequestSigningApacheInterceptor;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.visibility.report.Utils;
import com.inttra.mercury.visibility.report.error.model.ErrorReportParameters;
import org.elasticsearch.action.DocWriteResponse;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.ClearScrollResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.action.search.SearchType;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.unit.TimeValue;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.Operator;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.Scroll;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.FetchSourceContext;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ErrorReportProcessor {
    private static final String EDI_ID_KEY = "ediId";
    private static final String SCAC_KEY = "scacCode";
    private static final String EMAIL_KEY = "emailAddress";
    private static final String START_DATETIME_KEY = "startDatetime";
    private static final String END_DATETIME_KEY = "endDatetime";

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

                 /* TODO: Include parameters for date ranges */
                snsEvent.getRecords().forEach(snsRecord -> {
                    if (snsRecord != null &&
                            snsRecord.getSNS() != null &&
                            snsRecord.getSNS().getMessage() != null &&
                            snsRecord.getSNS().getMessage().trim().length() > 0) {
                        Map<String, String> requestParams = Utils.fromJson(Utils.OBJECT_MAPPER, snsRecord.getSNS().getMessage(), new TypeReference<Map<String, String>>() {});
                        if (requestParams != null) {
                            ErrorReportParameters errorReportParameters = new ErrorReportParameters();
                            errorReportParameters.setEdiId(requestParams.get(EDI_ID_KEY));
                            errorReportParameters.setScacCode(requestParams.get(SCAC_KEY));
                            errorReportParameters.setEmailAddress(requestParams.get(EMAIL_KEY));
                            errorReportParameters.setElasticSearchIndex("txtrack-event-" + LocalDate.now(Clock.systemUTC()).minusDays(1).format(DateTimeFormatter.ISO_DATE));
                            errorReportParameters.setEmailAddress(requestParams.get(EMAIL_KEY));
                            sendReport(errorReportParameters, esClient, logger);
                        }
                    }
                });

                logger.log("Closing scroll :" + succeeded);


            } catch (Exception ex) {
                logger.log("Error during processing: " + ex.toString());
            }
        }
    }

    private void sendReport(ErrorReportParameters errorReportParameters, RestHighLevelClient esClient, LambdaLogger logger) {
        SearchScrollRequest scrollRequest;
        final Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1L));
        logger.log(String.format("Collecting report data for EDI ID: %s, SCAC CODE: %s", errorReportParameters.getEdiId(), errorReportParameters.getScacCode()));

        SearchRequest searchRequest = getSearchRequest(maxBatchSize, dateTimeUpperLimt, scroll);
        SearchResponse response = esClient.search(searchRequest, RequestOptions.DEFAULT);
        SearchHit[] searchHits = response.getHits().getHits();
        String scrollId = response.getScrollId();
        logger.log("total hits: " + response.getHits().totalHits);

        int counter = 1;
        while (searchHits != null && searchHits.length > 0 && counter <= maxNumberOfBatches) {
            counter++;
            Set<String> idSet = getIdSetFromSearchHits(searchHits, dateTimeUpperLimt, logger);
            logger.log("Deleting from search: count: " + idSet.size());
            if (!idSet.isEmpty()) {
                BulkResponse bulkDeleteItemResponses = esClient.bulk(getBulkDeleteRequest(idSet), RequestOptions.DEFAULT);
                List<DeleteResponse> deleteResponseList = Arrays.stream(bulkDeleteItemResponses.getItems())
                        .map(bulkItemResponse -> (DeleteResponse) bulkItemResponse.getResponse()).collect(Collectors.toList());
                long deletedCount = deleteResponseList.stream().filter(deleteResponse -> DocWriteResponse.Result.DELETED.equals(deleteResponse.getResult()))
                        .count();
                long notFoundCount = deleteResponseList.stream().filter(deleteResponse -> DocWriteResponse.Result.NOT_FOUND.equals(deleteResponse.getResult()))
                        .count();
                logger.log(LocalDateTime.now() + ": DeletedCount: " + deletedCount + " NotFound: " + notFoundCount);
            }

            scrollRequest = new SearchScrollRequest(scrollId);
            scrollRequest.scroll(scroll);
            response = esClient.scroll(scrollRequest, RequestOptions.DEFAULT);
            scrollId = response.getScrollId();
            searchHits = response.getHits().getHits();
        }

        ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
        clearScrollRequest.addScrollId(scrollId);
        ClearScrollResponse clearScrollResponse = esClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
        boolean succeeded = clearScrollResponse.isSucceeded();

    }

    private SearchRequest getSearchRequest(int batchSize, OffsetDateTime dateTime, Scroll scroll) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                .query(QueryBuilders.rangeQuery(CREATED_DATE_UTC_FIELD).gte(null).lte(dateTime))
                .explain(false)
                .fetchSource(new FetchSourceContext(true, new String[] {CREATED_DATE_UTC_FIELD}, new String[]{}))
                .size(batchSize);
        return new SearchRequest()
                .searchType(SearchType.DFS_QUERY_THEN_FETCH)
                .source(searchSourceBuilder)
                .indices(BOOKING_INDICES)
                .types(BOOKING_TYPES)
                .scroll(scroll);
    }

    private void test(RestHighLevelClient esClient, ErrorReportParameters errorReportParameters) throws IOException {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        String scacCode = errorReportParameters.getScacCode();
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery().must(QueryBuilders.matchQuery("component", "visibility-inbound").operator(Operator.OR));

        // If not searching by SCAC CODE, then add another match
        if (scacCode == null || scacCode.trim().length() == 0) {
            boolQuery = boolQuery.must(QueryBuilders.matchQuery("component", "ce-transformer").operator(Operator.OR));
        }

        BoolQueryBuilder failedStatus = QueryBuilders.boolQuery()
                .should(QueryBuilders.matchQuery("status", "success").operator(Operator.OR))
                .should(QueryBuilders.matchQuery("eventContent.exitStatus", "success").operator(Operator.OR));

        boolQuery = boolQuery.mustNot(failedStatus);
        searchSourceBuilder.query(boolQuery);

        final Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1L));
        SearchRequest searchRequest = new SearchRequest("posts");
        searchRequest.scroll(scroll);
        searchRequest.source(searchSourceBuilder);

        SearchResponse searchResponse = esClient.search(searchRequest, RequestOptions.DEFAULT);
        String scrollId = searchResponse.getScrollId();
        SearchHit[] searchHits = searchResponse.getHits().getHits();

        while (searchHits != null && searchHits.length > 0) {

            SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
            scrollRequest.scroll(scroll);
            searchResponse = esClient.scroll(scrollRequest, RequestOptions.DEFAULT);
            scrollId = searchResponse.getScrollId();
            searchHits = searchResponse.getHits().getHits();
        }

        ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
        clearScrollRequest.addScrollId(scrollId);
        ClearScrollResponse clearScrollResponse = esClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
        boolean succeeded = clearScrollResponse.isSucceeded();
    }
}
