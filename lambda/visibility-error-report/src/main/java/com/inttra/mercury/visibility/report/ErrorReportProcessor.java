package com.inttra.mercury.visibility.report;

import com.amazonaws.auth.AWS4Signer;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.http.AWSRequestSigningApacheInterceptor;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import org.apache.http.HttpHost;
import org.elasticsearch.action.DocWriteResponse;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.ClearScrollResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.unit.TimeValue;
import org.elasticsearch.search.Scroll;
import org.elasticsearch.search.SearchHit;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ErrorReportProcessor {
    private String elasticSearchUrl = Utils.getenv("elasticsearchendpointurl", x -> x);
    private String awsRegion = Utils.getenv("awsregion", x -> x, "us-east-1");
    private String elasticSearchServiceName = Utils.getenv("elasticsearchservicename", x -> x, "es");
    private AWSCredentialsProvider credentialsProvider = new DefaultAWSCredentialsProviderChain();
    private AWS4Signer signer = Utils.createAWS4Signer(elasticSearchServiceName, awsRegion);
    private AWSRequestSigningApacheInterceptor interceptor = Utils.createAWSRequestSigningApacheInterceptor(elasticSearchServiceName, signer, credentialsProvider);

    public void handleRequest(SNSEvent request, Context context) {
        LambdaLogger logger = context.getLogger();
        SearchScrollRequest scrollRequest;
        try (RestHighLevelClient esClient = Utils.createElasticSearchClient(elasticSearchUrl, interceptor);) {

            final Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1L));
            OffsetDateTime dateTimeUpperLimt = OffsetDateTime.now().minusDays(maxTTL);
            logger.log("Delete older entries before: " + dateTimeUpperLimt);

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
            logger.log("Closing scroll :" + succeeded);


        } catch (Exception ex) {
            logger.log("Error during processing: " + ex.toString());
        }
    }

}
